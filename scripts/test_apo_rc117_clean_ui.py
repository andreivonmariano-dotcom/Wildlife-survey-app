"""RC117 source checks for coherent screen copy, transitions and data preservation."""
from pathlib import Path
import unittest
import xml.etree.ElementTree as ET

ROOT=Path(__file__).resolve().parents[1]
JAVA=ROOT/"app/src/main/java/org/phwildlife/survey"
def source(name): return (JAVA/name).read_text(encoding="utf-8")

class ApoCleanUi(unittest.TestCase):
    def test_one_entry_per_destination_and_clean_navigation(self):
        cards=source("ApoHomeUi.java")
        welcome=source("WelcomeActivity.java")
        self.assertNotIn("row.addView(index",cards)
        self.assertIn('row.setContentDescription("Open "+title+',cards)
        self.assertIn('tile.setContentDescription("Open "+title)',cards)
        self.assertIn('cfg.screenWidthDp<360||cfg.fontScale>=1.3f',cards)
        home=welcome.split("private void home(){",1)[1].split("private void bioToolsHub(){",1)[0]
        self.assertEqual(home.count("ApoHomeUi.module(this,"),1)
        self.assertEqual(home.count("ApoHomeUi.shortcutPair(this,"),1)
        for title in ("Living Atlas","Offline Map","Research Library"):
            self.assertEqual(home.count('"'+title+'"'),1)
        self.assertEqual(home.count('ApoHomeUi.section(this,"Explore"'),1)
        self.assertNotIn('End Survey is available while recording or paused.',welcome)
        self.assertIn('new String[]{"Field","Atlas","Map","Research","My Data"}',source("ApoShellBar.java"))
        atlas=source("LikasLibraryActivity.java")
        self.assertEqual(atlas.count('tile(body,"Species Atlas"'),0)
        self.assertIn('"Browse species"',atlas)
        self.assertIn('"TODAY IN ATLAS"',source("ApoSpeciesOfDay.java"))
        bibliography=source("PhLibraryBibliographyActivity.java")
        self.assertIn('PhLibrary2Ui.text(this,"Research Library"',bibliography)
        self.assertIn('matches.size()==1?" saved reference":" saved references"',bibliography)
        self.assertIn('tile(body,"Research Library"',atlas)

    def test_primary_action_and_compact_navigation_remain_readable(self):
        cards=source("ApoHomeUi.java")
        primary=cards.split("public static View primary(",1)[1].split("public static View resume(",1)[0]
        self.assertIn("actionRow.addView(actionTitle,new LinearLayout.LayoutParams(0,-2,1f))",primary)
        self.assertIn("arrow.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO)",primary)
        self.assertIn("content.setOnClickListener(v->open.run())",primary)
        shell=source("ApoShellBar.java")
        self.assertNotIn("item.setMaxLines(2)",shell)
        self.assertNotIn('"Papers","Data"',shell)
        self.assertIn('new String[]{"Field","Atlas","Map","Research","My Data"}',shell)
        self.assertIn("if(i==0||(stacked&&i==3))",shell)

    def test_home_header_reflows_without_abbreviating_identity(self):
        cards=source("ApoHomeUi.java")
        header=cards.split("public static View header(",1)[1].split("public static View module(",1)[0]
        self.assertIn("boolean stackHeader=cfg.screenWidthDp<360||cfg.fontScale>=1.3f",header)
        self.assertIn('label(a,"PHILIPPINE WILDLIFE"',header)
        self.assertIn("edition.setSingleLine(false)",header)
        self.assertNotIn("edition.setSingleLine(true)",header)
        self.assertIn("block.addView(config,settingsParams)",header)
        self.assertIn("config.setMinHeight(dp(a,48))",header)
        self.assertIn("config.setOnClickListener(v->settings.run())",header)
        self.assertIn("heading.setAccessibilityHeading(true)",cards)

    def test_recorder_keeps_lifecycle_without_duplicate_captions(self):
        recorder=source("MainActivity.java")
        for contract in ('UiKit.button(this,"End Survey","outline-danger")',
                         'SurveyClosePolicy.resolve(', '"Cancel Survey · Not Counted"',
                         '"End Incomplete"', '"Finish Complete"'):
            self.assertIn(contract,recorder)
        self.assertIn("timelineDraft.setVisibility(unfinished?View.VISIBLE:View.GONE)",recorder)
        self.assertIn('"Observations · "+timelineSavedCount',recorder)
        self.assertNotIn("content.addView(methodFocus)",recorder)
        self.assertIn('eventView.setVisibility("opportunistic".equals(method)&&target<=0?',recorder)

    def test_session_clock_is_independent_of_pause_duration(self):
        recorder=source("MainActivity.java")
        status=recorder.split("private void status(){",1)[1].split("private void exportZip(){",1)[0]
        self.assertIn("long wallElapsed=Math.max(0,now-startedAt);",status)
        self.assertIn("long activeElapsed=Math.max(0,wallElapsed-currentPausedMs(now));",status)
        clock=status.split("long activeElapsed=",1)[1].split("long unitElapsed=",1)[0]
        self.assertRegex(clock,r'sessionClockView\.setText\("Active "\+timeFmt\(activeElapsed/1000\)\+\s*" · Session "\+timeFmt\(wallElapsed/1000\)\);')
        self.assertNotIn("?",clock)

    def test_recorder_keyboard_reclaims_status_card_without_removing_actions(self):
        recorder=source("MainActivity.java")
        self.assertIn("if(compactHud!=null)compactHud.setVisibility(keyboardShown?View.GONE:View.VISIBLE)",recorder)
        self.assertIn("if(inputKeyboardVisible&&focused.isAttachedToWindow()&&focused.hasFocus())",recorder)
        self.assertIn("focused.requestRectangleOnScreen",recorder)
        self.assertIn('("Active "+timeFmt(activeElapsed/1000)',recorder)
        self.assertIn('"Expand session timing and station progress"',recorder)
        self.assertIn('"Collapse session timing and station progress"',recorder)
        self.assertIn('endSurveyButton.setOnClickListener(v->finishPrompt())',recorder)
        self.assertIn('saveButton.setOnClickListener(v->save())',recorder)
        self.assertIn('root.addView(footer)',recorder)

    def test_transition_theme_and_reduced_motion(self):
        manifest=(ROOT/"app/src/main/AndroidManifest.xml").read_text(encoding="utf-8")
        self.assertIn('android:name=".ApoApplication"',manifest)
        self.assertIn('android:theme="@style/ApoTheme"',manifest)
        themed=(ROOT/"app/src/main/res/values/apo_theme.xml").read_text()
        for key in ("activityOpenEnterAnimation","activityOpenExitAnimation",
                    "activityCloseEnterAnimation","activityCloseExitAnimation"):
            self.assertEqual(themed.count(key),1)
        root=ROOT/"app/src/main/res/anim"
        for name in ("apo_screen_enter","apo_screen_exit",
                     "apo_screen_back_enter","apo_screen_back_exit"):
            doc=ET.parse(root/(name+".xml")).getroot()
            self.assertEqual(doc.attrib["{http://schemas.android.com/apk/res/android}duration"],"155")
        app=source("ApoApplication.java")
        self.assertIn('getBoolean("reduced_motion",false)',app)
        self.assertIn("ValueAnimator.areAnimatorsEnabled()",app)
        self.assertIn("setWindowAnimations(reduced?0:R.style.ApoWindowAnimations)",app)

    def test_app_identity_database_and_map_source_remain_stable(self):
        self.assertIn('super(context,NAME,null,29)',source("FieldDb.java"))
        self.assertIn('getDatabasePath(FieldDb.NAME)',source("ApoOfflineMapActivity.java"))
        self.assertIn('SQLiteDatabase.OPEN_READONLY',source("ApoOfflineMapActivity.java"))
        gradle=(ROOT/"app/build.gradle").read_text()
        self.assertIn("versionCode 177",gradle)
        self.assertIn("org.phwildlife.survey.beta08",gradle)

if __name__=="__main__":
    unittest.main()
