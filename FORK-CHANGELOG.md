# Changes in this fork

This is a personal build of [Orgzly Revived](https://github.com/orgzly-revived/orgzly-android-revived),
on the `personal` branch of [cayek/orgzly-android-revived](https://github.com/cayek/orgzly-android-revived).
It is forked from upstream release **1.26.0** (`4d18dbc4`, "Merge branch 'release-1.26.0'").

Everything below differs from upstream. Upstream's own release notes are in
`metadata/en-US/changelogs/`.

## 1.26.0 (302) — 2026-12-21

- **LaTeX math rendering in note content.** Formulas are drawn in the note screen and in
  the notes list, in the text color, so dark mode works.
  - Supported: `$..$`, `\(..\)`, `$$..$$`, `\[..\]` and `\begin{equation|align|gather|multline|…}`,
    following org-mode's rules (`$5 and $10` is not math).
  - Math inside links, `=verbatim=`, `~code~` and `#+begin_src`/`example` blocks is left as text.
    Emphasis markers inside formulas (`$a_1 * b_2$`) are not styled.
  - The note text is not changed, and tapping a formula edits it at that place.
    Formulas with LaTeX errors stay as source, in the error color.
  - New setting: *Look & feel › Render math formulas* (on by default).
  - Uses [jlatexmath-android](https://github.com/noties/jlatexmath-android) 0.2.0
    (GPL-2.0-or-later with linking exception): offline, no WebView.
- **View/Edit button** in the note toolbar, to switch the content between the rendered
  view and the source.

## 1.26.0 (301) — 2026-12-19

- `obsidian://` links are clickable.

## 1.26.0 (300) — 2026-12-19

- Own application ID and release signing, so the build installs next to the official app.
  Signing settings are read from `app.properties`.
- Classic toolbar search is back: the Compose search page, filter editor and Refine button
  are removed. The saved-search editor is back to name and query fields.
- The search action is always shown on the notebooks screen. The preference that hid it is gone.
- The inline tag field with autocomplete is back, instead of the searchable tag selection menu.
