PUT YOUR PNGs HERE (transparent background, background already removed)
Everything is optional - missing files are drawn as placeholders.

assets/stage.png                  the battlefield (16:9)

assets/heroes/kyou_idle.png       standing
assets/heroes/kyou_levitate.png   ultimate pose
assets/heroes/kyou_hurt.png
assets/heroes/kyou_ko.png

assets/heroes/porca_idle.png      porca_hurt.png      porca_ko.png
assets/heroes/domiia_idle.png     domiia_hurt.png     domiia_ko.png
assets/heroes/tomacat_idle.png    tomacat_hurt.png    tomacat_ko.png
assets/heroes/khunoo_idle.png     khunoo_attack.png   khunoo_hurt.png   khunoo_ko.png

OPTIONAL hero-select pictures (shown on the pick-your-hero screen; if missing, the idle picture is used):
assets/heroes/kyou_select.png, porca_select.png, domiia_select.png, tomacat_select.png, khunoo_select.png

OPTIONAL effect images (assets/fx/): whale.png, kyou_sword.png (blade pointing UP),
holy_sword.png (pointing UP), tomato.png, spear.png

TIPS
- Keep the SAME character scale in every pose of a hero. Empty space around the character is trimmed automatically.
- The feet of the idle image should be at the bottom of the picture.
- If a hero is facing the wrong way, change facesRight in Defs.java (true = the PNG faces right).
- If the feet don't touch your stage's platform, change GY in BattleScreen.java (default 525).
