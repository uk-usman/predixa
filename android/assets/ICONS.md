# Predixa 3D icon assets
Place transparent PNG/WebP files (512x512, same render style as the Predixa logo) in `app/src/main/res/drawable-nodpi/` using these exact names.
Until a file exists, the app draws a glowing gradient fallback so nothing is broken.

Normal (blue/cyan lighting): ic3d_football, ic3d_brain, ic3d_home, ic3d_fixtures(=ic3d_trophy used for Fixtures tab), ic3d_chart (AI Picks tab),
ic3d_history (calendar/medal), ic3d_settings (Profile tab), ic3d_bell, ic3d_ticket, ic3d_trophy, ic3d_wallet, ic3d_shield, ic3d_stadium, ic3d_goal, ic3d_medal
VIP (purple + gold lighting): ic3d_crown

Tip: generate the set in one consistent session with an image/3D tool using your Predixa logo as the style reference, export with transparent backgrounds,
then run through https://squoosh.app to WebP to keep the APK small. Icon names the app looks up: football, brain, ticket, crown, home, chart, trophy, history, settings, bell.
