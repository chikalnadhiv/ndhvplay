//! First-run Register / Sign-in gate backed by Neon Auth.

use std::path::Path;
use std::sync::{Arc, Mutex};

use egui::{Align2, RichText, Sense, Ui, vec2};

use crate::auth::{self, Session, VerifyOutcome};
use crate::theme::{self, icon};

use super::{dialogs, shell, titlebar, widgets, App};

#[derive(Clone, Copy, PartialEq, Eq)]
pub(super) enum Mode {
    Register,
    Login,
}

enum Pending {
    SignedIn(Result<Session, String>),
    Verified(VerifyOutcome),
}

pub(super) struct State {
    base_url: Option<String>,
    pub(super) session: Option<Session>,
    mode: Mode,
    name: String,
    email: String,
    password: String,
    show_password: bool,
    busy: bool,
    error: Option<String>,
    pending: Arc<Mutex<Option<Pending>>>,
    verify_started: bool,
}

impl State {
    pub(super) fn new(data_dir: &Path) -> Self {
        let base_url = auth::base_url();
        let session = auth::load_session(data_dir);
        Self {
            base_url,
            session,
            mode: Mode::Register,
            name: String::new(),
            email: String::new(),
            password: String::new(),
            show_password: false,
            busy: false,
            error: None,
            pending: Arc::new(Mutex::new(None)),
            verify_started: false,
        }
    }

    pub(super) fn is_authenticated(&self) -> bool {
        self.session.is_some()
    }

    /// Verify a restored session once in the background so revoked/expired sessions
    /// are caught without blocking offline startup.
    pub(super) fn ensure_verified(&mut self, ctx: &egui::Context) {
        if self.verify_started {
            return;
        }
        self.verify_started = true;
        let (Some(url), Some(session)) = (self.base_url.clone(), self.session.clone()) else {
            return;
        };
        let slot = Arc::clone(&self.pending);
        let ctx = ctx.clone();
        std::thread::spawn(move || {
            let outcome = auth::verify_session(&url, &session);
            *slot.lock().unwrap() = Some(Pending::Verified(outcome));
            ctx.request_repaint();
        });
    }

    pub(super) fn poll(&mut self, data_dir: &Path) {
        let Some(event) = self.pending.lock().unwrap().take() else {
            return;
        };
        match event {
            Pending::SignedIn(Ok(session)) => {
                if let Err(e) = auth::save_session(data_dir, &session) {
                    log::warn!("failed to save auth session: {e:#}");
                }
                self.session = Some(session);
                self.password.clear();
                self.error = None;
                self.busy = false;
            }
            Pending::SignedIn(Err(err)) => {
                self.error = Some(err);
                self.busy = false;
            }
            Pending::Verified(VerifyOutcome::Valid(updated)) => {
                if let Err(e) = auth::save_session(data_dir, &updated) {
                    log::warn!("failed to update auth session: {e:#}");
                }
                self.session = Some(updated);
            }
            Pending::Verified(VerifyOutcome::Invalid) => {
                auth::clear_session(data_dir);
                self.session = None;
                self.mode = Mode::Login;
                self.error = Some(crate::tr!("auth-session-expired").to_owned());
            }
            Pending::Verified(VerifyOutcome::Offline) => {}
        }
    }

    pub(super) fn logout(&mut self, data_dir: &Path) {
        let old = self.session.take();
        auth::clear_session(data_dir);
        self.password.clear();
        self.error = None;
        self.mode = Mode::Login;
        if let (Some(url), Some(session)) = (self.base_url.clone(), old) {
            std::thread::spawn(move || auth::sign_out(&url, &session));
        }
    }

    fn submit(&mut self, ctx: &egui::Context) {
        if self.busy {
            return;
        }
        let Some(url) = self.base_url.clone() else {
            self.error = Some(crate::tr!("auth-error-not-configured").to_owned());
            return;
        };
        let check = match self.mode {
            Mode::Register => auth::validate_register_input(&self.name, &self.email, &self.password),
            Mode::Login => auth::validate_login_input(&self.email, &self.password),
        };
        if let Err(err) = check {
            self.error = Some(err);
            return;
        }
        self.busy = true;
        self.error = None;
        let mode = self.mode;
        let name = self.name.clone();
        let email = self.email.clone();
        let password = self.password.clone();
        let slot = Arc::clone(&self.pending);
        let ctx = ctx.clone();
        std::thread::spawn(move || {
            let res = match mode {
                Mode::Register => auth::sign_up(&url, &name, &email, &password),
                Mode::Login => auth::sign_in(&url, &email, &password),
            };
            *slot.lock().unwrap() = Some(Pending::SignedIn(res));
            ctx.request_repaint();
        });
    }

    fn submit_oauth(&mut self, ctx: &egui::Context, provider: &'static str) {
        if self.busy {
            return;
        }
        let Some(url) = self.base_url.clone() else {
            self.error = Some(crate::tr!("auth-error-not-configured").to_owned());
            return;
        };
        self.busy = true;
        self.error = None;
        let slot = Arc::clone(&self.pending);
        let ctx = ctx.clone();
        std::thread::spawn(move || {
            let res = auth::oauth_sign_in(&url, provider);
            *slot.lock().unwrap() = Some(Pending::SignedIn(res));
            ctx.request_repaint();
        });
    }
}

pub(super) fn gate(app: &mut App, ui: &mut Ui, screen: egui::Rect, now: f64) {
    let ctx = ui.ctx().clone();
    shell::background(app, ui, screen, now);

    // Subtle ambient glow behind the auth card so the backdrop has depth.
    let accent = egui::Color32::from_rgb(239, 68, 68);
    let center = screen.center();
    ui.painter().circle_filled(
        center - vec2(0.0, 90.0),
        (screen.width().min(screen.height()) * 0.42).max(220.0),
        egui::Color32::from_rgba_unmultiplied(accent.r(), accent.g(), accent.b(), 14),
    );
    ui.painter().circle_filled(
        center - vec2(0.0, 40.0),
        180.0,
        egui::Color32::from_rgba_unmultiplied(accent.r(), accent.g(), accent.b(), 10),
    );

    titlebar::drag_area(ui, egui::Rect::from_min_size(screen.min, vec2(screen.width(), titlebar::HEIGHT)), "auth-drag");

    let card_w = (screen.width() - 48.0).clamp(300.0, 400.0);
    let mut submit = false;

    egui::Area::new(egui::Id::unique("auth-gate"))
        .anchor(Align2::CENTER_CENTER, vec2(0.0, 0.0))
        .show(&ctx, |ui| {
            let card_fill = theme::surface_fill();
            let stroke = egui::Stroke::new(1.0, theme::glass(0.12));
            egui::Frame::new()
                .fill(card_fill)
                .stroke(stroke)
                .corner_radius(theme::corner(20.0))
                .inner_margin(egui::Margin::symmetric(32, 28))
                .show(ui, |ui| {
                    ui.set_width(card_w);
                    ui.spacing_mut().item_spacing.y = 0.0;

                    // Brand header
                    ui.horizontal(|ui| {
                        ui.spacing_mut().item_spacing.x = 10.0;
                        let (badge, _) = ui.allocate_exact_size(vec2(28.0, 28.0), Sense::hover());
                        ui.painter().rect_filled(badge, theme::corner(8.0), accent);
                        ui.painter().text(
                            badge.center(),
                            Align2::CENTER_CENTER,
                            icon::PLAY,
                            theme::icon_font(14.0),
                            egui::Color32::WHITE,
                        );
                        ui.label(RichText::new("ndhvplay").font(theme::semibold(16.0)).color(theme::text()));
                    });
                    ui.add_space(18.0);

                    let title = match app.auth.mode {
                        Mode::Register => crate::tr!("auth-register-title"),
                        Mode::Login => crate::tr!("auth-login-title"),
                    };
                    let subtitle = match app.auth.mode {
                        Mode::Register => crate::tr!("auth-register-subtitle"),
                        Mode::Login => crate::tr!("auth-login-subtitle"),
                    };

                    ui.label(RichText::new(title).font(theme::semibold(22.0)).color(theme::text()));
                    ui.add_space(5.0);
                    ui.label(RichText::new(subtitle).font(theme::regular(13.0)).color(theme::text_dim()));
                    ui.add_space(20.0);

                    mode_tabs(ui, &mut app.auth.mode, &mut app.auth.error, app.auth.busy);
                    ui.add_space(20.0);

                    if app.auth.mode == Mode::Register {
                        let resp = dialogs::text_field(ui, crate::tr!("auth-name-label"), &mut app.auth.name, false, crate::tr!("auth-name-hint"));
                        if resp.lost_focus() && ui.input(|i| i.key_pressed(egui::Key::Enter)) {
                            submit = true;
                        }
                        ui.add_space(14.0);
                    }

                    let email_resp = dialogs::text_field(ui, crate::tr!("auth-email-label"), &mut app.auth.email, false, crate::tr!("auth-email-hint"));
                    if email_resp.lost_focus() && ui.input(|i| i.key_pressed(egui::Key::Enter)) {
                        submit = true;
                    }
                    ui.add_space(14.0);

                    let pw_resp = password_field(ui, crate::tr!("auth-password-label"), &mut app.auth.password, &mut app.auth.show_password, crate::tr!("auth-password-hint"));
                    if pw_resp.lost_focus() && ui.input(|i| i.key_pressed(egui::Key::Enter)) {
                        submit = true;
                    }

                    if let Some(err) = &app.auth.error {
                        ui.add_space(14.0);
                        let err_color = egui::Color32::from_rgb(244, 113, 120);
                        egui::Frame::new()
                            .fill(egui::Color32::from_rgba_unmultiplied(236, 90, 100, 26))
                            .stroke(egui::Stroke::new(1.0, egui::Color32::from_rgba_unmultiplied(236, 90, 100, 75)))
                            .corner_radius(theme::corner(10.0))
                            .inner_margin(egui::Margin::symmetric(12, 9))
                            .show(ui, |ui| {
                                ui.set_width(ui.available_width());
                                ui.label(RichText::new(err).font(theme::regular(12.5)).color(err_color));
                            });
                    }

                    ui.add_space(22.0);
                    let label = match app.auth.mode {
                        Mode::Register => crate::tr!("auth-register-submit"),
                        Mode::Login => crate::tr!("auth-login-submit"),
                    };
                    if primary_submit_button(ui, label, app.auth.busy) {
                        submit = true;
                    }

                    ui.add_space(16.0);
                    ui.horizontal(|ui| {
                        let line_w = ((ui.available_width() - 120.0) * 0.5).max(16.0);
                        let (r1, _) = ui.allocate_exact_size(vec2(line_w, 12.0), Sense::hover());
                        ui.painter().line_segment([egui::pos2(r1.left(), r1.center().y), egui::pos2(r1.right(), r1.center().y)], egui::Stroke::new(1.0, theme::glass(0.12)));
                        ui.label(RichText::new("atau masuk dengan").font(theme::regular(11.5)).color(theme::text_faint()));
                        let (r2, _) = ui.allocate_exact_size(vec2(line_w, 12.0), Sense::hover());
                        ui.painter().line_segment([egui::pos2(r2.left(), r2.center().y), egui::pos2(r2.right(), r2.center().y)], egui::Stroke::new(1.0, theme::glass(0.12)));
                    });
                    ui.add_space(12.0);
                    let mut oauth_provider: Option<&'static str> = None;
                    ui.horizontal(|ui| {
                        let btn_w = (ui.available_width() - 10.0) * 0.5;
                        if oauth_button(ui, btn_w, "Google", app.auth.busy) {
                            oauth_provider = Some("google");
                        }
                        ui.add_space(10.0);
                        if oauth_button(ui, btn_w, "Facebook", app.auth.busy) {
                            oauth_provider = Some("facebook");
                        }
                    });
                    if let Some(p) = oauth_provider {
                        app.auth.submit_oauth(&ctx, p);
                    }
                });
        });

    if submit {
        app.auth.submit(&ctx);
    }

    titlebar::window_buttons(&ctx);
    titlebar::resize_edges(&ctx);
}

fn primary_submit_button(ui: &mut Ui, label: &str, busy: bool) -> bool {
    let (rect, _) = ui.allocate_exact_size(vec2(ui.available_width(), 44.0), Sense::hover());
    if busy {
        ui.painter().rect_filled(rect, theme::corner(10.0), theme::glass(0.10));
        ui.scope_builder(egui::UiBuilder::new().max_rect(rect), |ui| {
            ui.centered_and_justified(|ui| {
                ui.horizontal(|ui| {
                    widgets::loader(ui);
                    ui.add_space(8.0);
                    ui.label(RichText::new(crate::tr!("auth-please-wait")).font(theme::semibold(13.5)).color(theme::text_dim()));
                });
            });
        });
        return false;
    }

    let resp = widgets::named(
        ui.interact(rect, ui.scope_id().with("auth-submit"), Sense::click()),
        label,
    )
    .on_hover_cursor(egui::CursorIcon::PointingHand);
    let h = theme::anim_bool(ui.ctx(), resp.id.with("h"), resp.hovered(), 0.12);
    let fill = if resp.is_pointer_button_down_on() {
        theme::with_alpha(theme::text(), 0.84)
    } else {
        theme::lerp_color(theme::text(), theme::with_alpha(theme::text(), 0.90), h)
    };
    ui.painter().rect_filled(rect, theme::corner(10.0), fill);
    ui.painter().text(
        rect.center(),
        Align2::CENTER_CENTER,
        label,
        theme::semibold(14.0),
        theme::on_text(),
    );
    resp.clicked()
}

fn oauth_button(ui: &mut Ui, width: f32, label: &str, busy: bool) -> bool {
    let (rect, _) = ui.allocate_exact_size(vec2(width, 40.0), Sense::hover());
    let resp = widgets::named(
        ui.interact(rect, ui.scope_id().with(("oauth", label)), Sense::click()),
        label,
    )
    .on_hover_cursor(if busy { egui::CursorIcon::Default } else { egui::CursorIcon::PointingHand });
    let h = theme::anim_bool(ui.ctx(), resp.id.with("h"), resp.hovered() && !busy, 0.12);
    ui.painter().rect_filled(rect, theme::corner(10.0), theme::glass(0.08 + 0.05 * h));
    ui.painter().rect_stroke(rect, theme::corner(10.0), egui::Stroke::new(1.0, theme::glass(0.14)), egui::StrokeKind::Inside);
    ui.painter().text(
        rect.center(),
        Align2::CENTER_CENTER,
        label,
        theme::semibold(13.0),
        if busy { theme::text_faint() } else { theme::text() },
    );
    !busy && resp.clicked()
}

fn mode_tabs(ui: &mut Ui, mode: &mut Mode, error: &mut Option<String>, busy: bool) {
    let (track, _) = ui.allocate_exact_size(vec2(ui.available_width(), 38.0), Sense::hover());
    ui.painter().rect_filled(track, theme::corner(10.0), theme::glass(0.08));
    let options = [
        (Mode::Register, crate::tr!("auth-tab-register")),
        (Mode::Login, crate::tr!("auth-tab-login")),
    ];
    let w = (track.width() - 6.0) / options.len() as f32;
    for (i, (value, label)) in options.into_iter().enumerate() {
        let r = egui::Rect::from_min_size(track.min + vec2(3.0 + w * i as f32, 3.0), vec2(w, track.height() - 6.0));
        let resp = widgets::named(ui.interact(r, ui.scope_id().with(("auth-mode", i)), Sense::click()), label)
            .on_hover_cursor(egui::CursorIcon::PointingHand);
        let on = *mode == value;
        let s = theme::anim_bool(ui.ctx(), resp.id.with("s"), on, 0.15);
        let h = theme::anim_bool(ui.ctx(), resp.id.with("h"), resp.hovered(), 0.12);
        let fill = theme::lerp_color(theme::glass(0.06 * h), theme::text(), s);
        if fill.a() > 0 {
            ui.painter().rect_filled(r, theme::corner(8.0), fill);
        }
        let color = theme::lerp_color(theme::with_alpha(theme::text(), 0.7 + 0.3 * h), theme::on_text(), s);
        ui.painter().text(r.center(), Align2::CENTER_CENTER, label, theme::semibold(13.0), color);
        if resp.clicked() && !busy && *mode != value {
            *mode = value;
            *error = None;
        }
    }
}

fn password_field(ui: &mut Ui, label: &str, text: &mut String, show: &mut bool, hint: &str) -> egui::Response {
    ui.label(RichText::new(label).font(theme::semibold(12.5)).color(theme::text_dim()));
    ui.add_space(6.0);
    let (rect, _) = ui.allocate_exact_size(vec2(ui.available_width(), 42.0), Sense::hover());
    let bg = ui.painter().add(egui::Shape::Noop);
    let toggle_label = if *show { crate::tr!("auth-hide-password") } else { crate::tr!("auth-show-password") };
    let toggle_w = 52.0;
    let inner = egui::Rect::from_min_max(
        rect.min + vec2(14.0, 4.0),
        egui::pos2(rect.right() - toggle_w - 6.0, rect.bottom() - 4.0),
    );
    let resp = ui.put(
        inner,
        egui::TextEdit::singleline(text)
            .password(!*show)
            .align(Align2::LEFT_CENTER)
            .hint_text(RichText::new(hint).color(theme::text_faint()))
            .font(theme::regular(14.0))
            .frame(egui::Frame::NONE)
            .desired_width(inner.width()),
    );
    let toggle_rect = egui::Rect::from_min_max(
        egui::pos2(rect.right() - toggle_w - 4.0, rect.top() + 4.0),
        egui::pos2(rect.right() - 4.0, rect.bottom() - 4.0),
    );
    let toggle_resp = widgets::named(
        ui.interact(toggle_rect, ui.scope_id().with("pw-toggle"), Sense::click()),
        toggle_label,
    )
    .on_hover_cursor(egui::CursorIcon::PointingHand);
    let toggle_color = if toggle_resp.hovered() { theme::text() } else { theme::text_faint() };
    ui.painter().text(toggle_rect.center(), Align2::CENTER_CENTER, toggle_label, theme::semibold(12.0), toggle_color);
    if toggle_resp.clicked() {
        *show = !*show;
    }
    let focus = theme::anim_bool(ui.ctx(), resp.id.with("focus"), resp.has_focus(), 0.15);
    ui.painter().set(
        bg,
        egui::Shape::Vec(vec![
            egui::Shape::rect_filled(rect, theme::corner(10.0), theme::glass(0.08 + 0.03 * focus)),
            egui::Shape::rect_stroke(rect, theme::corner(10.0), egui::Stroke::new(1.0, theme::glass(0.06 + 0.18 * focus)), egui::StrokeKind::Inside),
        ]),
    );
    resp
}
