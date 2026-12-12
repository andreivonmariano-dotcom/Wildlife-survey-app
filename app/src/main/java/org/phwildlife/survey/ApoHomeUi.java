package org.phwildlife.survey;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Consistent field-first navigation and readable native workspace components. */
public final class ApoHomeUi {
    private ApoHomeUi() {}

    private static int dp(Activity a,float value){return ApoVisualSystem.dp(a,value);}

    private static TextView label(Activity a,String value,int size,int color,boolean weight) {
        TextView text=new TextView(a);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);
        text.setIncludeFontPadding(true);
        if(weight)text.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
        return text;
    }

    private static RippleDrawable tapBackground(Activity a,int fill,int border,int radius) {
        return new RippleDrawable(ColorStateList.valueOf(0x27336245),
            ApoVisualSystem.surface(a,fill,border,radius),null);
    }

    public static View header(Activity a,Runnable settings){
        LinearLayout block=new LinearLayout(a);
        block.setOrientation(LinearLayout.VERTICAL);
        block.setPadding(dp(a,1),dp(a,5),dp(a,1),dp(a,16));
        LinearLayout top=new LinearLayout(a);
        top.setGravity(Gravity.CENTER_VERTICAL);
        android.content.res.Configuration cfg=a.getResources().getConfiguration();
        boolean stackHeader=cfg.screenWidthDp<360||cfg.fontScale>=1.3f;
        ImageView emblem=new ImageView(a);
        emblem.setImageResource(R.drawable.apo_splash_mark);
        emblem.setScaleType(ImageView.ScaleType.FIT_CENTER);
        emblem.setContentDescription(null);
        emblem.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams icon=new LinearLayout.LayoutParams(dp(a,40),dp(a,40));
        icon.rightMargin=dp(a,9);
        top.addView(emblem,icon);
        LinearLayout identity=new LinearLayout(a);
        identity.setOrientation(LinearLayout.VERTICAL);
        TextView brand=label(a,"APO",27,ApoVisualSystem.INK,true);
        brand.setLetterSpacing(.01f);
        identity.addView(brand);
        // Readable compact subtitle for narrow screens with 200% font scaling.
        TextView edition=label(a,"PHILIPPINE WILDLIFE",11,ApoVisualSystem.MUTED,true);
        edition.setSingleLine(false);
        edition.setBreakStrategy(android.text.Layout.BREAK_STRATEGY_HIGH_QUALITY);
        edition.setLetterSpacing(ApoVisualSystem.largeText(a)?0f:.075f);
        identity.addView(edition);
        top.addView(identity,new LinearLayout.LayoutParams(0,-2,1));
        TextView config=label(a,"Settings",14,ApoVisualSystem.FOREST,true);
        config.setGravity(Gravity.CENTER);
        config.setMinWidth(dp(a,76));
        config.setMinHeight(dp(a,48));
        config.setPadding(dp(a,10),dp(a,9),dp(a,10),dp(a,9));
        config.setBackground(tapBackground(a,ApoVisualSystem.FIELD_BACKGROUND,
            ApoVisualSystem.INPUT_BORDER,12));
        config.setContentDescription("Open settings");
        config.setClickable(true);
        config.setFocusable(true);
        config.setOnClickListener(v->settings.run());
        if(stackHeader){
            block.addView(top,new LinearLayout.LayoutParams(-1,-2));
            LinearLayout.LayoutParams settingsParams=new LinearLayout.LayoutParams(-2,-2);
            settingsParams.gravity=Gravity.END;
            settingsParams.topMargin=dp(a,4);
            block.addView(config,settingsParams);
        }else{
            top.addView(config);
            block.addView(top,new LinearLayout.LayoutParams(-1,-2));
        }
        return block;
    }

    /** One accessible card component for top-level destinations. */
    public static View module(Activity a,String number,String title,String description,Runnable open) {
        return navigationCard(a,number,title,description,open,false);
    }

    /** A compact, adaptive pair of Home shortcuts. Each child remains a complete
     * native touch target. At narrow widths or large system text, stack them. */
    public static View shortcutPair(Activity a,String first,Runnable firstAction,
            String second,Runnable secondAction) {
        LinearLayout pair=new LinearLayout(a);
        android.content.res.Configuration cfg=a.getResources().getConfiguration();
        boolean stacked=cfg.screenWidthDp<360||cfg.fontScale>=1.3f;
        pair.setOrientation(stacked?LinearLayout.VERTICAL:LinearLayout.HORIZONTAL);
        View left=shortcut(a,first,firstAction);
        View right=shortcut(a,second,secondAction);
        if(stacked){
            pair.addView(left,new LinearLayout.LayoutParams(-1,-2));
            LinearLayout.LayoutParams next=new LinearLayout.LayoutParams(-1,-2);
            next.topMargin=dp(a,8);
            pair.addView(right,next);
        }else{
            pair.addView(left,new LinearLayout.LayoutParams(0,-1,1f));
            LinearLayout.LayoutParams next=new LinearLayout.LayoutParams(0,-1,1f);
            next.leftMargin=dp(a,8);
            pair.addView(right,next);
        }
        return pair;
    }

    private static View shortcut(Activity a,String title,Runnable open){
        LinearLayout tile=new LinearLayout(a);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER_VERTICAL);
        tile.setMinimumHeight(dp(a,68));
        tile.setPadding(dp(a,14),dp(a,12),dp(a,14),dp(a,12));
        tile.setBackground(tapBackground(a,ApoVisualSystem.LEAF_PALE,
            ApoVisualSystem.BORDER,14));
        TextView heading=label(a,title,16,ApoVisualSystem.FOREST,true);
        heading.setBreakStrategy(android.text.Layout.BREAK_STRATEGY_HIGH_QUALITY);
        tile.addView(heading,new LinearLayout.LayoutParams(-1,-2));
        tile.setTag("apo_home_shortcut_"+title);
        tile.setContentDescription("Open "+title);
        tile.setClickable(true);
        tile.setFocusable(true);
        tile.setOnClickListener(v->open.run());
        return tile;
    }

    /** Smaller card for a secondary, contextual tool. */
    public static View tool(Activity a,String number,String title,String description,Runnable open) {
        return navigationCard(a,number,title,description,open,true);
    }

    private static View navigationCard(Activity a,String number,String title,
            String description,Runnable open,boolean compact) {
        LinearLayout row=new LinearLayout(a);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(a,compact?58:66));
        row.setPadding(dp(a,15),dp(a,compact?10:13),
            dp(a,13),dp(a,compact?10:13));
        row.setBackground(tapBackground(a,ApoVisualSystem.SURFACE,
            ApoVisualSystem.BORDER,16));

        LinearLayout copy=new LinearLayout(a);
        copy.setOrientation(LinearLayout.VERTICAL);
        TextView heading=label(a,title,compact?16:18,ApoVisualSystem.INK,true);
        heading.setBreakStrategy(android.text.Layout.BREAK_STRATEGY_HIGH_QUALITY);
        copy.addView(heading);
        if(description!=null&&!description.trim().isEmpty()){
            TextView sub=label(a,description,13,ApoVisualSystem.MUTED,false);
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
            lp.topMargin=dp(a,4);
            copy.addView(sub,lp);
        }
        row.addView(copy,new LinearLayout.LayoutParams(0,-2,1f));

        TextView chevron=label(a,"›",26,ApoVisualSystem.FOREST,false);
        chevron.setGravity(Gravity.CENTER);
        chevron.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        row.addView(chevron,new LinearLayout.LayoutParams(dp(a,25),-2));
        row.setClickable(true);
        row.setFocusable(true);
        row.setContentDescription("Open "+title+(description==null||description.trim().isEmpty()?"":". "+description));
        row.setOnClickListener(v->open.run());
        LinearLayout wrapper=new LinearLayout(a);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.bottomMargin=dp(a,8);
        wrapper.addView(row,lp);
        return wrapper;
    }

    public static View section(Activity a,String title,String description){
        LinearLayout block=new LinearLayout(a);
        block.setOrientation(LinearLayout.VERTICAL);
        block.setPadding(dp(a,2),dp(a,15),dp(a,2),dp(a,11));
        TextView heading=label(a,title,20,ApoVisualSystem.INK,true);
        if(android.os.Build.VERSION.SDK_INT>=28)heading.setAccessibilityHeading(true);
        block.addView(heading);
        if(description!=null&&!description.trim().isEmpty()){
            TextView sub=label(a,description,14,ApoVisualSystem.MUTED,false);
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
            lp.topMargin=dp(a,5);block.addView(sub,lp);
        }
        return block;
    }

    public static TextView note(Activity a,String value) {
        TextView note=label(a,value,13,ApoVisualSystem.MUTED,false);
        note.setPadding(dp(a,2),dp(a,9),dp(a,2),dp(a,12));
        return note;
    }

    /** One dominant action per Home, above all editorial content. */
    public static View primary(Activity a,String title,String description,Runnable open) {
        LinearLayout content=new LinearLayout(a);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_VERTICAL);
        content.setPadding(dp(a,18),dp(a,15),dp(a,18),dp(a,15));
        content.setMinimumHeight(dp(a,88));
        content.setBackground(new RippleDrawable(ColorStateList.valueOf(0x50FFFFFF),
            ApoVisualSystem.surface(a,ApoVisualSystem.FOREST,Color.TRANSPARENT,18),null));
        LinearLayout actionRow=new LinearLayout(a);
        actionRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView actionTitle=label(a,title,20,Color.WHITE,true);
        actionTitle.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        actionRow.addView(actionTitle,new LinearLayout.LayoutParams(0,-2,1f));
        TextView arrow=label(a,"›",26,Color.WHITE,false);
        arrow.setGravity(Gravity.CENTER);
        arrow.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        actionRow.addView(arrow,new LinearLayout.LayoutParams(dp(a,24),-2));
        content.addView(actionRow,new LinearLayout.LayoutParams(-1,-2));
        if(description!=null&&!description.trim().isEmpty()){
            TextView sub=label(a,description,13,0xFFE5F2E7,false);
            sub.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
            lp.topMargin=dp(a,4);content.addView(sub,lp);
        }
        content.setContentDescription(title+
            (description==null||description.isEmpty()?"":". "+description));
        content.setClickable(true);
        content.setFocusable(true);
        content.setOnClickListener(v->open.run());
        return content;
    }

    public static View resume(Activity a,Runnable open){
        return primary(a,"Resume Survey","Continue your active field session",open);
    }

    /** A truthful, noninteractive planned destination cannot become a dead-end route. */
    public static View preview(Activity a,String title,String status){
        LinearLayout row=new LinearLayout(a);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(dp(a,15),dp(a,13),dp(a,15),dp(a,13));
        row.setBackground(ApoVisualSystem.surface(a,ApoVisualSystem.LEAF_PALE,
            ApoVisualSystem.BORDER,16));
        row.addView(label(a,title,17,ApoVisualSystem.FOREST,true));
        TextView message=label(a,status,13,ApoVisualSystem.MUTED,false);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.topMargin=dp(a,3);row.addView(message,lp);
        return row;
    }
}
