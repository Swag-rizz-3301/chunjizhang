package com.justin.jizhang;
import android.animation.*;
import android.app.*;
import android.content.*;
import android.database.*;
import android.database.sqlite.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.media.SoundPool;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.text.*;
import android.view.*;
import android.view.animation.*;
import android.widget.*;
import java.text.*;
import java.util.*;
import java.io.*;
import org.json.*;
import android.net.Uri;

public class MainActivity extends Activity {
    // Apple-style palette
    static final int BG=0xFFF5F5F7, CARD=0xFFFFFFFF, LINE=0xFFE8E8ED;
    // v16.99 夜晚主题: INK/SUB swap to light-on-dark in applyThemePalette
    static int INK=0xFF1D1D1F, SUB=0xFF5F5F66;
    static final int BLUE=0xFF0A74E0, GREEN=0xFF1CA65A, RED=0xFFE53A2E, ORANGE=0xFFFF9F0A, DARK=0xFF1D1D1F;
    // v13.9 界面颜色 (owner 2026-12-26): first launch asks 男生/女生;
    // 男生 = current blue UI, 女生 = pink UI (pink backdrop/cards/
    // capsules, 毛玻璃 kept). Choice saved in prefs ui_theme and
    // changeable any time from 资产页「界面颜色」. accent() is the
    // theme colour everywhere BLUE used to mean "primary UI" (fab,
    // selected capsules/chips/tab, save buttons...); brand/category
    // blues （支付宝/交通） stay blue in both themes.
    static final int PINK=0xFFF24E93;
    static boolean girlTheme=false;
    // v14.7 搭配好的主题 (owner 2026-12-26: 干脆直接给几个色调搭配
    // 好的选项; 自己调的色调盘/胶囊分别调/透明度滑杆全部删除,
    // 只留主题选择 + 首次男生/女生). Each theme is a coordinated
    // palette: accent drives backdrop/cards/selected capsules via
    // accent(), and the semantic/light capsule groups get matching
    // shades. currentTheme=-1 = 男生蓝/女生粉 preset.
    // v14.8 高级感撞色 (owner 2026-12-26: 色彩搭配要有高级感,
    // 撞色搭配): every theme is a 主色 + 撞色辅色 pair. 主色 drives
    // 保存/底部tab/卡片色调/深色汇总卡, 撞色 drives 选中胶囊/
    // 筛选chips/日期选中/＋按钮, and the aurora backdrop glows in
    // both hues - two colours in deliberate tension, not one hue
    // washed lighter and darker.
    // v14.9 owner-supplied 撞色色卡 (exact hex from his cards).
    // THEME_SWATCH = the two card colours IN NAME ORDER, used only
    // for the chooser buttons: hard left/right split, NO gradient
    // between them - v14.8 blended 主色->撞色 through a mid mix, so
    // complementary pairs (blue+yellow) turned olive/grey and the
    // button colour did not match its name (owner screenshot).
    // THEME_COLORS = UI roles: 主色 is the darker/readable colour
    // (保存/tab/卡片色调), 撞色 the other (选中/＋); where the card's
    // first colour is the light one the roles swap, swatch order
    // does not. 酡颜色 UI主色 is a deepened shade for text contrast;
    // its button still shows the exact card hex.
    static final String[] THEME_NAMES={"皇家蓝 × 碧落", "克莱因蓝 × 艾绿", "幽绿 × 春辰", "酡颜色 × 牙色", "爱马仕橙 × 深蓝色", "靛蓝 × 赤香", "铜绿 × 蒸栗色", "马尔斯绿 × 玫瑰粉", "黛蓝 × 藕荷", "树莓粉 × 哑光炭黑", "青柠绿 × 炭黑灰", "冰薄荷绿 × 樱桃红", "樱花粉 × 墨绿色", "湖水蓝 × 珊瑚红", "松石蓝 × 艳玫红", "秋枫红 × 墨绿", "墨黑色 × 香芋紫", "极夜黑 × 瀑布蓝", "纯净白 × 浅灰", "夜晚 × 深蓝", "加州落日 × 太平洋", "像素游戏 × 街机霓虹", "卡通贴纸 × 奶油泡泡"};
    static final String[] THEME_ICONS={"🎨 ","🎨 ","🎨 ","🎨 ","🎨 ","🎨 ",
        "🎨 ","🎨 ","🎨 ","🎨 ","🎨 ","🎨 ","🎨 ","🎨 ","🎨 ","🎨 ","🎨 ","🎨 ","🎨 ","🌙 ","🌴 ","👾 ","🎈 "};
    // v16.97 纯净白主题 (owner reference: 白底/浅灰卡片/黑字/少量彩色点缀)
    static boolean whiteTheme(){return currentTheme==18;}
    static boolean darkTheme(){return currentTheme==19||currentTheme==21;}
    // v17.27 加州风格主题 (was iOS 26 系统): 落日橙/太平洋青/沙滩暖白/棕榈绿, 液态玻璃
    static boolean iosTheme(){return currentTheme==20;}
    // v17.29 owner-approved previews: pixel arcade + cartoon sticker.
    static boolean pixelTheme(){return currentTheme==21;}
    static boolean cartoonTheme(){return currentTheme==22;}
    // v17.34 (owner: 胶囊字体居中, 上下间隔一致): pixel/cartoon glass
    // reserves right/bottom room inside its bounds for the offset
    // shadow, so the VISIBLE capsule is smaller than the view.
    // Centring text in the view left it right/down of the visible
    // capsule (top gap > bottom gap). Capsule padding adds the
    // reserve back on right/bottom so text centres in the visible
    // rect with equal top/bottom gaps.
    static float capReserveR(){return 0f;} // v17.39 no offset shadow reserve
    static float capReserveB(){return 0f;} // v17.39 no offset shadow reserve
    static boolean lightSummary(){return whiteTheme();} // v17.25 iOS summary = system-blue glass, white text
    static final int[][] THEME_SWATCH={
        {0xFF28517F,0xFFC7E1FA},
        {0xFF012696,0xFFA4E2C6},
        {0xFF56765E,0xFFCBDA99},
        {0xFFED9874,0xFFE9EEB9},
        {0xFFFF770F,0xFF000026},
        {0xFF0C567D,0xFFEDB79C},
        {0xFF549688,0xFFF4EAC5},
        {0xFF01847F,0xFFF9D2E4},
        {0xFF425066,0xFFE4C6D0},
        {0xFFE63A7A,0xFF1A191E},
        {0xFFBFFF00,0xFF222222},
        {0xFF98FF98,0xFFD2042D},
        {0xFFFFB7C5,0xFF014421},
        {0xFF4ED7F1,0xFFFF5A5F},
        {0xFF00CED1,0xFFFF1493},
        {0xFFE34234,0xFF0F5132},
        {0xFF0A0C0F,0xFFC88FFE},
        {0xFF000000,0xFF50C4D3},
        {0xFFF4F4F1,0xFFE3E3DE},
        {0xFF10141F,0xFF3A5A8C},
        {0xFFFF8A5B,0xFF12A5B4},
        {0xFF101A3A,0xFF39FF88},
        {0xFFFF4B4B,0xFFFFD93D}}; // v17.29 像素街机 / 卡通贴纸
    // 主色, 撞色, 支出, 收入, 删除, 浅色胶囊（取消/未选中/输入/导出导入）
    static final int[][] THEME_COLORS={
        {0xFF28517F,0xFFC7E1FA,0xFFE53A2E,0xFF1CA65A,0xFFD92D20,0xFFF4F9FE},
        {0xFF012696,0xFFA4E2C6,0xFFE53A2E,0xFF1CA65A,0xFFD92D20,0xFFEDF9F4},
        {0xFF56765E,0xFFCBDA99,0xFFE53A2E,0xFF1CA65A,0xFFD92D20,0xFFF5F8EB},
        {0xFFC1704F,0xFFE9EEB9,0xFFE53A2E,0xFF1CA65A,0xFFD92D20,0xFFFBFCF1},
        {0xFFFF770F,0xFF000026,0xFFE53A2E,0xFF1CA65A,0xFFD92D20,0xFFFFE4CF},
        {0xFF0C567D,0xFFEDB79C,0xFFE53A2E,0xFF1CA65A,0xFFD92D20,0xFFFBF1EB},
        {0xFF549688,0xFFF4EAC5,0xFFE53A2E,0xFF1CA65A,0xFFD92D20,0xFFFDFBF3},
        {0xFF01847F,0xFFF9D2E4,0xFFE53A2E,0xFF1CA65A,0xFFD92D20,0xFFFEF6FA},
        {0xFF425066,0xFFE4C6D0,0xFFE53A2E,0xFF1CA65A,0xFFD92D20,0xFFFAF4F6},
        {0xFFE63A7A,0xFF1A191E,0xFFE53A2E,0xFF1CA65A,0xFFD92D20,0xFFFAD8E4},
        {0xFF222222,0xFFBFFF00,0xFFE53A2E,0xFF1CA65A,0xFFD92D20,0xFFF2FFCC},
        {0xFFD2042D,0xFF98FF98,0xFFE53A2E,0xFF1CA65A,0xFFD92D20,0xFFEAFFEA},
        {0xFF014421,0xFFFFB7C5,0xFFE53A2E,0xFF1CA65A,0xFFD92D20,0xFFFFF1F3},
        {0xFFFF5A5F,0xFF4ED7F1,0xFFE53A2E,0xFF1CA65A,0xFFD92D20,0xFFDCF7FC},
        {0xFFFF1493,0xFF00CED1,0xFFE53A2E,0xFF1CA65A,0xFFD92D20,0xFFCCF5F6},
        {0xFFE34234,0xFF0F5132,0xFFE53A2E,0xFF1CA65A,0xFFD92D20,0xFFF9D9D6},
        {0xFF0A0C0F,0xFFC88FFE,0xFFE53A2E,0xFF1CA65A,0xFFD92D20,0xFFF4E9FF},
        {0xFF000000,0xFF50C4D3,0xFFE53A2E,0xFF1CA65A,0xFFD92D20,0xFFDCF3F6},
        {0xFF3A3A3C,0xFF6A8CAF,0xFFD95D54,0xFF3D9A6C,0xFFC94F45,0xFFECECE8},
        {0xFF8FB4E8,0xFF5B8DEF,0xFFFF7A6B,0xFF4CC38A,0xFFC40000,0xFF232936},
        {0xFF0E7C86,0xFFFF7A45,0xFFFF5A4E,0xFF1FA36B,0xFFE5484D,0xFFFFEEDD},
        {0xFF39FF88,0xFFFFD93D,0xFFFF4D6D,0xFF39FF88,0xFFFF3355,0xFF18233F},
        {0xFF2D9CDB,0xFFFF4B4B,0xFFFF4B4B,0xFF22B573,0xFFE63946,0xFFFFF3D6}}; // v17.29 像素 / 卡通
    static int clashAccent=0;
    static int clash(){return clashAccent!=0?clashAccent:accent();}
    static int currentTheme=-1;
    // v14.0 色调盘 DIY (owner 2026-12-26): user picks any 主色 with a
    // hue/透明度 sliders in 资产页「界面颜色」; customAccent!=0 wins
    // over the 男生蓝/女生粉 presets (kept as one-tap presets). Every
    // tinted surface (glass fills, aurora backdrop, dark summary card,
    // tab pill, wheel band, calendar heat) derives from accent() via
    // the helpers below, so a DIY colour recolours the whole UI, not
    // just the capsules. Saved in prefs ui_theme=custom + ui_custom.
    static int customAccent=0;
    static int accent(){return customAccent!=0?customAccent:(girlTheme?PINK:BLUE);}
    // v14.2 透明度滑杆 (owner 2026-12-26): 色调盘去掉色板圆点,改加
    // 透明度. v14.3 (owner: 透明度调的是胶囊的不是卡片的): it fades
    // CAPSULES ONLY (coloured/white pill buttons, chips, segment +
    // tab selected pill, wheel centre band, FAB). Cards, dialogs and
    // the tab bar keep the tuned v14.1 opacity at every setting.
    // Saved in prefs ui_glass_transparency, independent of the
    // 男生蓝/女生粉/custom colour choice (presets keep it).
    static float glassTransparency=0f;
    static float glassOpacity(){return 1f-0.55f*Math.max(0f,Math.min(1f,glassTransparency));}
    // Coloured capsules fade gentler so white text keeps contrast.
    static float capsuleOpacity(){return 0.5f+0.5f*glassOpacity();}
    // v14.4 胶囊颜色分别调 (owner 2026-12-26): 保存/删除/选中/＋
    // each get their own colour + 胶囊透明度, tuned in 界面颜色 with
    // their own 色调盘. v14.5 (owner: 还有其他好多胶囊): EVERY
    // capsule type is its own group - 支出/收入/分类选中圆/账户选中/
    // 取消/筛选chips/底部tab选中/日期选中/新增账户/导出导入/关闭/
    // 未选中/输入胶囊/滚轮中心 included, all listed in 界面颜色.
    // Stored 0 / -1 = follow the default: 支出=RED, 收入=GREEN,
    // 取消/导出导入/未选中/输入=light grey glass, 分类选中圆=each
    // category's own colour, 筛选/账户/tab/日期/滚轮 follow 选中,
    // 新增账户/关闭 follow 保存, the rest accent(). 男生蓝/女生粉
    // presets reset every group back to following the preset.
    // Prefs ui_cap_color_0..17 / ui_cap_trans_0..17 (0..3 = v14.4).
    static final int CAP_SAVE=0,CAP_DELETE=1,CAP_SEL=2,CAP_FAB=3,
        CAP_EXPENSE=4,CAP_INCOME=5,CAP_CATEGORY=6,CAP_ACCOUNT=7,
        CAP_CANCEL=8,CAP_CHIP=9,CAP_TAB=10,CAP_DATE=11,CAP_ADDACC=12,
        CAP_SYNC=13,CAP_CLOSE=14,CAP_UNSEL=15,CAP_INPUT=16,CAP_WHEEL=17;
    static final int CAP_COUNT=18;
    // v14.6 (owner: 你要告诉我具体的胶囊对应点名字): every name
    // says exactly where that capsule lives in the app.
    static final String[] CAP_NAMES={
        "保存胶囊（记一笔/改记录的「保存」）",
        "删除胶囊（改记录「删除」+删除确认+抖动小红叉）",
        "选中胶囊（周/月/年、全部等切换的选中项）",
        "＋按钮（右下角记一笔大圆钮）",
        "支出胶囊（分析/查询/记一笔「支出」切换）",
        "收入胶囊（分析/查询/记一笔「收入」切换）",
        "分类选中圆（记一笔选中的餐饮/交通等分类圆）",
        "账户选中胶囊（记一笔选中的微信/支付宝等账户）",
        "取消胶囊（各弹窗的「取消」按钮）",
        "筛选chips（查询页时间/分类/账户筛选选中项）",
        "底部tab选中胶囊（底部明细/分析/查询/资产选中项）",
        "日期选中胶囊（日历/日期选择选中的那天）",
        "新增账户胶囊（资产页「＋ 新增账户」）",
        "导出导入胶囊（资产页导出/导入同步文件）",
        "关闭胶囊（分类详情/彩蛋弹窗「关闭」）",
        "未选中胶囊（没选中的分类圆/账户/筛选等）",
        "输入胶囊（备注/日期/时间/回到今天）",
        "滚轮中心胶囊（选年月/时间滚轮中间那行）"};
    static final String[] CAP_ICONS={"💾 ","🗑️ ","✅ ","➕ ","📤 ","📥 ",
        "🎨 ","👛 ","↩️ ","🔎 ","🧭 ","📅 ","➕ ","🔄 ","✖️ ","⚪ ","⌨️ ","🎡 "};
    static final String[] CAP_PREVIEW={"保存","删除","周","＋","支出","收入",
        "餐饮","微信","取消","本月","资产","15日","＋ 新增账户",
        "导出同步文件","关闭","未选中","📅 日期","2026年"};
    static final int[] capColorStored=new int[CAP_COUNT];
    static final float[] capTransStored=new float[CAP_COUNT];
    static{java.util.Arrays.fill(capTransStored,-1f);}
    // Groups that follow another group until tuned separately.
    static int capParent(int g){
        switch(g){
            case CAP_CHIP: case CAP_ACCOUNT: case CAP_TAB:
            case CAP_DATE: case CAP_WHEEL: return CAP_SEL;
            case CAP_ADDACC: case CAP_CLOSE: return CAP_SAVE;
            default: return -1;}}
    // Light-glass groups: pale grey/white until the user colours them.
    static boolean capLightDefault(int g){
        return capColorStored[g]==0&&(g==CAP_CANCEL||g==CAP_SYNC
            ||g==CAP_UNSEL||g==CAP_INPUT||g==CAP_WHEEL);}
    static int capColor(int g){
        if(capColorStored[g]!=0)return capColorStored[g];
        switch(g){
            case CAP_DELETE: case CAP_EXPENSE: return RED;
            case CAP_INCOME: return GREEN;
            case CAP_CANCEL: case CAP_SYNC:
            case CAP_UNSEL: case CAP_INPUT: return 0xFFE9E9EB;
            default:
                int par=capParent(g);
                return par>=0?capColor(par):accent();}}
    static float capTrans(int g){
        if(capTransStored[g]>=0f)return capTransStored[g];
        int par=capParent(g);
        return par>=0?capTrans(par):glassTransparency;}
    static float capLuminance(int c){
        return (0.299f*Color.red(c)+0.587f*Color.green(c)
            +0.114f*Color.blue(c))/255f;}
    // Label colour that stays readable on the group's capsule: dark
    // text on light/pale capsules, white on saturated ones.
    static int capTextColor(int g){
        if(g==CAP_EXPENSE)return Color.WHITE; // v17.84 owner: 支出选中文字白色 (night-theme salmon luminance crossed dark-text threshold)
        if(capLightDefault(g))return darkTheme()?Color.WHITE:INK;
        return capLuminance(capColor(g))>0.62f?0xFF1D1D1F:Color.WHITE;}
    static int capTextColorFor(int g,int fallback){
        int eff=capColorStored[g]!=0?capColorStored[g]:fallback;
        return capLuminance(eff)>0.62f?0xFF1D1D1F:Color.WHITE;}
    static int capUnselText(){
        return capColorStored[CAP_UNSEL]!=0?capTextColor(CAP_UNSEL):SUB;}
    static float capsuleOpacityFor(int g){
        if(g<0)return capsuleOpacity();
        float t=Math.max(0f,Math.min(1f,capTrans(g)));
        return 0.5f+0.5f*(1f-0.55f*t);}
    static boolean anyCapCustom(){
        for(int i=0;i<CAP_COUNT;i++)if(capColorStored[i]!=0||capTransStored[i]>=0f)return true;
        return false;}
    static int scaleAlpha(int c,float f){
        return alphaC(c,Math.max(0,Math.min(255,(int)((c>>>24)*f+0.5f))));}
    static int mixC(int c,int o,float f){
        int r=(int)(Color.red(c)+(Color.red(o)-Color.red(c))*f);
        int g=(int)(Color.green(c)+(Color.green(o)-Color.green(c))*f);
        int b=(int)(Color.blue(c)+(Color.blue(o)-Color.blue(c))*f);
        return 0xFF000000|(r<<16)|(g<<8)|b;}
    static int alphaC(int c,int a){return (a<<24)|(c&0x00FFFFFF);}
    // accent mixed toward white: f=0.88 is the pale glass tint that
    // used to be hard-coded EAF4FF (boy) / FFEAF4 (girl).
    static int tintC(float f){return mixC(accent(),0xFFFFFFFF,f);}
    // v16.38 (owner 2026-12-26): 渐变颜色加深，不是整体颜色 -
    // a card gradient stop with its hue deepened (saturation
    // lifted, value kept high) so BOTH ends read clearly
    // coloured - even a pastel 撞色 - while the card's overall
    // brightness stays at the v16.36 level (the bright mid stop
    // compensates the deeper ends). Near-grey theme colours
    // (black themes) stay a soft grey, never a fake hue.
    static int gradStopC(int c,float whiteMix,float satMin,
            float satMax,float valMin){
        int out=mixC(c,0xFFFFFFFF,whiteMix);
        float[] hsv=new float[3];Color.colorToHSV(out,hsv);
        if(hsv[1]>0.03f){
            hsv[1]=Math.min(satMax,Math.max(hsv[1]*1.6f,satMin));
            hsv[2]=Math.max(hsv[2],valMin);
        }else hsv[2]=Math.max(hsv[2],0.72f);
        hsv[2]=Math.min(hsv[2],0.98f);
        return Color.HSVToColor(hsv);}
    static int glowC(){return alphaC(mixC(accent(),0xFFFFFFFF,0.45f),0x33);}
    static int hueC(float shift,float sat,float val){
        float[] hsv=new float[3];Color.colorToHSV(accent(),hsv);
        hsv[0]=(hsv[0]+shift+360f)%360f;hsv[1]=sat;hsv[2]=val;
        return Color.HSVToColor(hsv);}
    static final String[] CATS={"餐饮","交通","购物","娱乐","学习","医疗","通讯","日用","社交","办公","快递","其他"};
    static final String[] ICONS={"__line_food__","__line_bus__","__line_bag__","__line_game__","__line_book__","__line_pill__","__line_phone__","__line_bottle__","__line_people__","__line_brief__","__line_box__","__line_list__"};
    static final int[] COLORS={0xFFFF9F0A,BLUE,RED,0xFFBF5AF2,GREEN,0xFFE84A5F,0xFF2E8FE8,0xFFAC8E68,0xFFFFD60A,0xFF5E5CE6,0xFF98989D,0xFFAEAEB2};
    // Income categories (owner added 红包 + 其他 2026-12-25; 其他 is
    // remark-driven - he writes what it was in the note). 微信/支付宝 are NOT
    // categories - they are accounts the money lands in, chosen in the
    // account row below the categories (owner, 2026-12-25: 上面是收入的
    // 分类，底下是收入到哪个账户的选择).
    static final String[] IN_CATS={"生活费","工资","兼职","理财","红包","其他"};
    // Legacy records may still carry 微信/支付宝 (or the even older
    // 微信收入/支付宝收入) as their category. Normalize the old long names
    // so those rows keep displaying/merging as one legacy category in
    // stats and lists; new records never pick them as a category.
    static String normCat(String cat){
        if("微信收入".equals(cat))return "微信";
        if("支付宝收入".equals(cat))return "支付宝";
        if("其他收入".equals(cat))return "其他";
        return cat;
    }
    // v16.14 (owner 2026-12-26): 红包 and 转账红包 are both 红包 -
    // merge them into ONE 红包 row in category-income displays
    // (本月分类收入 / 分析收入构成 / category detail grouping).
    // Display-layer only: stored records keep their original
    // category, 查询 filters still list 转账红包 separately, and
    // 记一笔 still records 微信/支付宝-only income as 转账红包.
    // Inside the 红包 detail the split is by ACCOUNT instead.
    static String displayCat(String cat,int type){
        cat=normCat(cat);
        if(type==1&&"转账红包".equals(cat))return "红包";
        return cat;
    }
    static final String[] IN_ICONS={"__line_living__","__line_salary__","__line_clock__","__line_chart__","__line_red__","__line_star__"};
    static final int[] IN_COLORS={GREEN,BLUE,0xFF2E8FE8,0xFFFF9F0A,RED,0xFF98989D};
    static final String[] ACCOUNTS={"现金","微信","支付宝","银行卡","校园卡","其他账户"};
    static final String[] ACCOUNT_ICONS={"__line_cash__","__wechat__","__alipay__","__line_card__","__line_school__","__line_dots__"};

    SQLiteDatabase db; Calendar month=Calendar.getInstance();
    FrameLayout content; LinearLayout[] pages=new LinearLayout[4]; ScrollView[] scrollers=new ScrollView[4];
    TextView[] tabTvs=new TextView[4]; View[] tabCells=new View[4]; LineIconView[] tabIcons=new LineIconView[4]; AuroraView auroraView; FrameLayout tabBar; FrameLayout tabMainBar; FrameLayout tabSearchBar; int tab=0; Button fab; View tabPill; boolean pillPlaced=false; ValueAnimator tabPillAnim;
    boolean tabDragging=false,tabDragVibrated=false; int tabHover=-1; float tabDownBarX=0,tabLastBarX=0,tabPrevBarX=0; long tabDownAt=0; Runnable tabLongRun;
    // v17.10 elastic capsule physics: spring-follow center + velocity
    float tabPhysX=0,tabPhysV=0,tabTargetCenter=0,tabFingerVel=0; long tabLastMoveAt=0,tabPhysLastAt=0; boolean tabPhysOn=false; Runnable tabPhysRun;
    // query state
    String qText="", qCat="全部", qAccount="全部账户", qStart=null, qEnd=null, qRange="全部时间"; int qType=-1;
    LinearLayout qResultBox, qChipBox, qAccBox, qTypeBox; TextView qSummary;
    final ArrayList<TextView> qRangeChips=new ArrayList<>();
    float shownTotal=0;
    String calSelDate=null; LinearLayout calDayBox;
    // iOS-style jiggle delete mode (owner-requested 2026-12-26): long-press
    // a record on 明细/查询 and every record card wobbles with a red × badge
    // at its top-right corner, like deleting apps on iOS. Tap × -> glass
    // confirm; cancel or tap blank space -> exit jiggle mode.
    boolean jiggleMode=false;
    final ArrayList<View> jiggleCards=new ArrayList<>();
    final ArrayList<View> jiggleBadges=new ArrayList<>();
    // Non-record components that wobble along in jiggle mode (owner:
    // 长按时所有的组件都要抖动, like iOS edit mode; bottom tab bar and
    // the ＋ button live outside the page and stay still for exiting).
    final ArrayList<View> extraJiggle=new ArrayList<>();
    // v16.92 (owner: 日历每个日期分别独立抖动): the calendar is one
    // canvas View, so it cannot join extraJiggle as a whole - it is
    // registered here and rotates each date tile on its own phase
    // inside onDraw, driven by the same jiggle animator.
    final ArrayList<CalendarHeatView> calendarJiggleViews=new ArrayList<>();
    View jiggleScope=null;
    ValueAnimator jiggleAnimator=null;
    // Jiggle never pauses for dialog zooms (owner 2026-12-26: entering
    // 支出构成详情卡顿一下才出现抖动): rows rotate via display-list
    // transforms (GPU-cheap, no hardware layer in jiggle mode), so the
    // wobble runs in sync with the popup expansion from frame one.
    // Last finger-down position (raw screen coords): dialogs grow out of
    // the tapped card/icon and shrink back into it, iOS-style, instead
    // of suddenly appearing in the centre.
    float lastTouchRawX=0,lastTouchRawY=0; long lastTouchAt=0;
    // Easter egg (owner 2026-12-26): five quick taps on the 淳记账 title.
    int eggTapCount=0; long eggLastTapAt=0;
    void recordTouchOrigin(MotionEvent e){
        lastTouchRawX=e.getRawX(); lastTouchRawY=e.getRawY();
        lastTouchAt=android.os.SystemClock.uptimeMillis();
    }
    public boolean dispatchTouchEvent(MotionEvent e){
        if(e.getActionMasked()==MotionEvent.ACTION_DOWN)recordTouchOrigin(e);
        return super.dispatchTouchEvent(e);
    }
    // Per-record-row metadata carried in the wrap's tag.
    static class RowMeta{
        long id; String date; float phase; boolean draggable;
        boolean seenAttached=false;
        Runnable afterDelete; View inner; View scope; Runnable beforeEdit; View wrap;
        ValueAnimator shadowAnim;
        ValueAnimator edgeAnim; // v16.47 rim/sheen fade
        Runnable onEditChanged; // edit saved/deleted: caller refreshes its surface
        RowMeta(long id,String date,float phase,boolean draggable,Runnable afterDelete){
            this.id=id;this.date=date;this.phase=phase;
            this.draggable=draggable;this.afterDelete=afterDelete;}
    }
    // iOS drag-to-reorder state (home 流水, same-day group only).
    View dragView=null, dragCandidate=null;
    float dragDownRawY=0, dragLastRawY=0, dragStartTop=0, dragComp=0;
    int dragOldIdx=0, dragNewIdx=0;
    boolean dragging=false;
    long suppressClickUntil=0;
    final ArrayList<View> dragSiblings=new ArrayList<>();
    // Physical squeeze while dragging (owner 2026-12-26: 不同卡片之间
    // 要有挤压效果，像真实的物理世界): each sibling carries spring
    // state {shift, shiftVel, squeeze, squeezeVel} and a target
    // {shift, squeeze} recomputed from the dragged card's proximity on
    // every move. A 60fps spring integrator moves them, so a card the
    // dragged one approaches is first pushed aside and compressed
    // (scaleY down, scaleX up a touch), then rebounds with a slight
    // overshoot once the dragged card passes - never an instant jump.
    final HashMap<View,float[]> dragSibState=new HashMap<>();
    final HashMap<View,float[]> dragSibTarget=new HashMap<>();
    final android.os.Handler dragHandler=new android.os.Handler(android.os.Looper.getMainLooper());
    final Runnable dragPhysics=new Runnable(){
        public void run(){
            if(!dragging||dragView==null)return;
            final float dt=1f/60f;
            for(View sib:dragSiblings){
                if(sib==dragView)continue;
                float[] st=dragSibState.get(sib), tg=dragSibTarget.get(sib);
                if(st==null||tg==null)continue;
                // Under-damped springs: stiff enough to keep up with
                // the finger, loose enough to overshoot and settle
                // like a real object instead of snapping to the slot.
                st[1]+=(260f*(tg[0]-st[0])-21f*st[1])*dt;
                st[0]+=st[1]*dt;
                st[3]+=(320f*(tg[1]-st[2])-17f*st[3])*dt;
                st[2]+=st[3]*dt;
                if(st[2]>1.15f){st[2]=1.15f;st[3]=0f;}
                if(st[2]<-0.4f){st[2]=-0.4f;st[3]=0f;}
                sib.setTranslationY(st[0]);
                // Compression with a hint of sideways bulge; squeeze
                // overshooting below zero on release = rebound bulge.
                sib.setScaleY(1f-0.085f*st[2]);
                sib.setScaleX(1f+0.02f*st[2]);
            }
            dragHandler.postDelayed(this,16);
        }};
    final Runnable dragAutoScroll=new Runnable(){
        public void run(){
            if(!dragging||dragView==null)return;
            ScrollView sv=scrollers[tab]; // drag works on 明细 and 分析日历
            if(sv!=null){
                int[] loc=new int[2]; sv.getLocationInWindow(loc);
                int delta=0;
                int step=dp(11);
                if(dragLastRawY<loc[1]+dp(80))delta=-step;
                else if(dragLastRawY>loc[1]+sv.getHeight()-dp(120))delta=step;
                if(delta!=0){
                    int before=sv.getScrollY(); sv.scrollBy(0,delta);
                    dragComp+=sv.getScrollY()-before;
                    updateDragPosition();
                }
            }
            dragHandler.postDelayed(this,16);
        }};
    // v16.77 (owner 2026-12-26: 长按颜色胶囊编辑位置顺序):
    // theme-capsule drag-to-reorder inside 界面颜色. Same physical
    // model as the 流水 drag (spring squeeze + elastic landing),
    // kept separate because rows carry a theme index tag, not a
    // RowMeta, and the order persists in SharedPreferences.
    View themeDragView=null;
    ScrollView themeDragScroll=null;
    float themeDragDownRawY=0,themeDragLastRawY=0,themeDragStartTop=0,themeDragComp=0;
    int themeDragOldIdx=0,themeDragNewIdx=0;
    boolean themeDragging=false;
    ValueAnimator themeJiggleAnimator=null; // v16.78 long-press wiggle
    // v16.79 (owner: 像长按删除那样一直抖动，除非点了空白处):
    // long-press enters a persistent sort-edit mode - capsules keep
    // jiggling after the finger lifts, drags can continue, and only
    // a blank-area tap (or 取消/back/dismiss) exits. Tapping a
    // capsule in edit mode never selects that theme.
    boolean themeEditMode=false;
    LinearLayout themeEditList=null;
    // v16.87 (owner: 资产账户长按编辑模式排序抖动): the same
    // persistent-jiggle drag machinery drives 资产账户 rows;
    // this flag picks the save target (accounts_v1 order vs
    // ui_theme_order). Rows carry their Account as the tag.
    boolean dragIsAccount=false;
    // v16.89 (owner: 整个页面的所有胶囊都要抖动，但是能拖动的
    // 只有那个账户): non-account capsules/cards on 资产页 that
    // wobble along in account edit mode. Registered fresh by
    // buildAssets(); only account rows are draggable.
    final ArrayList<View> assetJiggleViews=new ArrayList<>();
    final ArrayList<View> accountBadges=new ArrayList<>(); // v16.99 account delete ×
    // v16.89 scope expansion (owner: 将这个抖动效果运到所有的
    // 胶囊，当我长按某个可以长按的胶囊进入编辑模式或者删除
    // 模式时): 界面颜色 dialog capsules outside the reorderable
    // list （男生蓝/女生粉/取消） wobble along in colour edit
    // mode, each with its own phase; only theme capsules drag.
    final ArrayList<View> themeJiggleViews=new ArrayList<>();
    View themeDragCandidate=null;
    final ArrayList<View> themeDragRows=new ArrayList<>();
    final HashMap<View,float[]> themeDragState=new HashMap<>();
    final HashMap<View,float[]> themeDragTarget=new HashMap<>();
    final Runnable themeDragPhysics=new Runnable(){
        public void run(){
            if(!themeDragging||themeDragView==null)return;
            final float dt=1f/60f;
            for(View sib:themeDragRows){
                if(sib==themeDragView)continue;
                float[] st=themeDragState.get(sib),tg=themeDragTarget.get(sib);
                if(st==null||tg==null)continue;
                st[1]+=(260f*(tg[0]-st[0])-21f*st[1])*dt;
                st[0]+=st[1]*dt;
                st[3]+=(320f*(tg[1]-st[2])-17f*st[3])*dt;
                st[2]+=st[3]*dt;
                if(st[2]>1.15f){st[2]=1.15f;st[3]=0f;}
                if(st[2]<-0.4f){st[2]=-0.4f;st[3]=0f;}
                sib.setTranslationY(st[0]);
                sib.setScaleY(1f-0.085f*st[2]);
                sib.setScaleX(1f+0.02f*st[2]);
            }
            dragHandler.postDelayed(this,16);
        }};
    final Runnable themeDragAutoScroll=new Runnable(){
        public void run(){
            if(!themeDragging||themeDragView==null)return;
            ScrollView sv=themeDragScroll;
            if(sv!=null){
                int[] loc=new int[2];sv.getLocationInWindow(loc);
                int delta=0;
                int step=dp(10);
                if(themeDragLastRawY<loc[1]+dp(70))delta=-step;
                else if(themeDragLastRawY>loc[1]+sv.getHeight()-dp(70))delta=step;
                if(delta!=0){
                    int before=sv.getScrollY();sv.scrollBy(0,delta);
                    themeDragComp+=sv.getScrollY()-before;
                    updateThemeDragPosition();
                }
            }
            dragHandler.postDelayed(this,16);
        }};
    // Saved capsule order: a permutation of theme indices. Anything
    // malformed (old install, future theme count change) falls back
    // to the built-in order, appending any missing themes at the end.
    int[] loadThemeOrder(){
        int n=THEME_NAMES.length;
        int[] order=new int[n];boolean[] seen=new boolean[n];int k=0;
        String saved=getSharedPreferences("jizhang",MODE_PRIVATE)
            .getString("ui_theme_order","");
        if(saved!=null&&!saved.isEmpty()){
            for(String part:saved.split(",")){
                try{int v=Integer.parseInt(part.trim());
                    if(v>=0&&v<n&&!seen[v]){seen[v]=true;order[k++]=v;}
                }catch(Exception e){}
            }
        }
        for(int i=0;i<n;i++)if(!seen[i])order[k++]=i;
        return order;
    }
    void saveThemeOrder(LinearLayout list){
        StringBuilder sb=new StringBuilder();
        for(int i=0;i<list.getChildCount();i++){
            Object tag=list.getChildAt(i).getTag();
            if(tag instanceof Integer){
                if(sb.length()>0)sb.append(',');
                sb.append((Integer)tag);
            }
        }
        getSharedPreferences("jizhang",MODE_PRIVATE).edit()
            .putString("ui_theme_order",sb.toString()).apply();
    }
    // v16.87: persist 资产账户 row order - accounts_v1 itself is
    // stored in display order, so re-saving the reordered list
    // (same Account objects, keys unchanged) is the whole job.
    void saveAccountOrder(LinearLayout list){
        ArrayList<Account> ordered=new ArrayList<>();
        for(int i=0;i<list.getChildCount();i++){
            Object tag=list.getChildAt(i).getTag();
            if(tag instanceof Account)ordered.add((Account)tag);
        }
        if(ordered.size()==loadAccounts().size()&&!ordered.isEmpty())
            saveAccounts(ordered);
    }
    // v16.88 (owner: 这个抖动效果要和那个明细页面的抖动效果一样，
    // 小震动，高频率): ONE shared wobble for 明细流水 long-press
    // delete AND 资产账户/颜色胶囊 edit mode, so the amplitude and
    // frequency can never drift apart again.
    // v16.90 (owner: 要小幅度高频率抖动，所有胶囊要一致): every
    // capsule on every page uses this single function - smaller
    // amplitude (0.5deg), higher frequency (34 rad/s, ~5.4Hz),
    // v16.91 (owner: 抖动幅度大一点): amplitude raised to 1.0deg, frequency kept.
    // only the phase differs per capsule.
    static float jiggleRotation(double t,float phase){
        return (float)(Math.sin(t*34.0+phase)*1.0);
    }
    // v16.78/v16.79: runs for the whole edit mode, not just one
    // drag: the dragged capsule stays level so it tracks the
    // finger cleanly, every other capsule keeps wiggling after
    // the finger lifts. Phase from theme index / account key so
    // reordering does not jump; account phase uses the same
    // golden-ratio spread as RowMeta on the 明细 page.
    void startThemeJiggle(){
        if(themeJiggleAnimator!=null&&themeJiggleAnimator.isRunning())return;
        if(themeJiggleAnimator!=null){
            themeJiggleAnimator.cancel();themeJiggleAnimator=null;}
        final long t0=android.os.SystemClock.uptimeMillis();
        themeJiggleAnimator=ValueAnimator.ofFloat(0f,1f);
        themeJiggleAnimator.setDuration(1000);
        themeJiggleAnimator.setRepeatCount(ValueAnimator.INFINITE);
        themeJiggleAnimator.setInterpolator(new LinearInterpolator());
        themeJiggleAnimator.addUpdateListener(a->{
            if(!themeEditMode||themeEditList==null)return;
            double t=(android.os.SystemClock.uptimeMillis()-t0)/1000.0;
            for(int i=0;i<themeEditList.getChildCount();i++){
                View c=themeEditList.getChildAt(i);
                if(c==themeDragView){c.setRotation(0f);continue;}
                Object tag=c.getTag();
                float phase=tag instanceof Integer?(Integer)tag*1.37f
                    :tag instanceof Account
                        ?(float)((Math.abs(((Account)tag).key.hashCode())
                            *0.6180339887)%1.0)*6.2831855f
                        :i*1.37f;
                c.setRotation(jiggleRotation(t,phase));
            }
            // v16.89: every other capsule on 资产页 wobbles too
            // (same shared small/high-frequency rotation); they
            // are never the dragged view, so no level exception.
            // Owner supplement: 每个胶囊分别活动 - each capsule
            // gets its own golden-ratio phase and rotates alone;
            // no horizontal row （导出/导入 are registered singly,
            // not syncRow) or vertical column (account rows singly,
            // not accList/ac) ever jiggles as one container.
            ArrayList<View> extraEdit=dragIsAccount
                ?assetJiggleViews:themeJiggleViews;
            {
                for(int i=0;i<extraEdit.size();i++){
                    View c=extraEdit.get(i);
                    if(c.isAttachedToWindow()){
                        float phase=(float)(((i+1)*0.6180339887)%1.0)
                            *6.2831855f+0.71f;
                        c.setRotation(jiggleRotation(t,phase));
                    }
                }
            }
        });
        themeJiggleAnimator.start();
    }
    void stopThemeJiggle(){
        if(themeJiggleAnimator!=null){
            themeJiggleAnimator.cancel();themeJiggleAnimator=null;}
        if(themeEditList!=null)
            for(int i=0;i<themeEditList.getChildCount();i++)
                themeEditList.getChildAt(i).setRotation(0f);
        for(View c:themeDragRows)c.setRotation(0f);
        for(View c:assetJiggleViews)c.setRotation(0f);
        for(View c:themeJiggleViews)c.setRotation(0f);
    }
    void enterThemeEdit(LinearLayout list){
        if(themeEditMode&&themeEditList==list){startThemeJiggle();return;}
        if(themeEditMode)exitThemeEdit();
        themeEditMode=true;themeEditList=list;
        if(dragIsAccount)for(View b:accountBadges)b.setVisibility(View.VISIBLE);
        // Rasterise each wobbling capsule once (same as delete-mode
        // jiggle): per-frame rotation is then a GPU transform
        // instead of repainting liquid-glass shaders 60x/s.
        for(int i=0;i<list.getChildCount();i++)
            list.getChildAt(i).setLayerType(View.LAYER_TYPE_HARDWARE,null);
        for(View c:dragIsAccount?assetJiggleViews:themeJiggleViews)
            c.setLayerType(View.LAYER_TYPE_HARDWARE,null);
        startThemeJiggle();
    }
    void exitThemeEdit(){
        if(!themeEditMode)return;
        themeEditMode=false;
        for(View b:accountBadges)b.setVisibility(View.GONE);
        if(themeDragging){
            if(themeEditList!=null&&themeEditList.isAttachedToWindow())
                endThemeDrag(true);
            else{themeDragging=false;themeDragView=null;}
        }
        themeDragCandidate=null;
        stopThemeJiggle();
        if(themeEditList!=null)
            for(int i=0;i<themeEditList.getChildCount();i++){
                View c=themeEditList.getChildAt(i);
                c.setRotation(0f);
                c.setLayerType(View.LAYER_TYPE_NONE,null);
            }
        themeEditList=null;
        for(View c:assetJiggleViews){
            c.setRotation(0f);
            c.setLayerType(View.LAYER_TYPE_NONE,null);
        }
        for(View c:themeJiggleViews){
            c.setRotation(0f);
            c.setLayerType(View.LAYER_TYPE_NONE,null);
        }
        if(dragIsAccount){dragIsAccount=false;themeDragScroll=null;}
    }
    // Blank-area tap exits edit mode (owner: 除非我点了空白处).
    // Non-consuming, like exitJiggleOnBlankTap: scrolling still
    // works and capsule/button taps never reach here as blank taps
    // because those children consume their own touches.
    void exitThemeEditOnBlankTap(final View v){
        final float[] down=new float[2];final long[] downAt=new long[1];
        v.setOnTouchListener((view,e)->{
            if(e.getActionMasked()==MotionEvent.ACTION_DOWN){
                down[0]=e.getRawX();down[1]=e.getRawY();
                downAt[0]=android.os.SystemClock.uptimeMillis();
            }else if(e.getActionMasked()==MotionEvent.ACTION_UP
                    &&themeEditMode&&!themeDragging){
                float dx=e.getRawX()-down[0],dy=e.getRawY()-down[1];
                if(dx*dx+dy*dy<dp(12)*dp(12)
                   &&android.os.SystemClock.uptimeMillis()-downAt[0]<450)
                    exitThemeEdit();
            }
            return false;
        });
    }
    void startThemeDrag(View view){startThemeDrag(view,false);}
    void startThemeDrag(View view,boolean isAccount){
        // v17.55: a stale drag (missed UP/CANCEL) must never block
        // dragging the next capsule - finish it before starting.
        if(themeDragging&&themeDragView==view)return;
        if(themeDragging)endThemeDrag(true);
        dragIsAccount=isAccount;
        if(isAccount)themeDragScroll=scrollers[3];
        if(!(view.getParent() instanceof LinearLayout))return;
        LinearLayout parent=(LinearLayout)view.getParent();
        enterThemeEdit(parent); // jiggle persists after this drag
        themeDragging=true;themeDragView=view;
        themeDragStartTop=view.getTop();
        themeDragComp=0;
        // Claim the gesture so the dialog ScrollView stops
        // intercepting moves for the rest of the drag.
        parent.requestDisallowInterceptTouchEvent(true);
        themeDragRows.clear();
        for(int i=0;i<parent.getChildCount();i++)themeDragRows.add(parent.getChildAt(i));
        themeDragOldIdx=themeDragRows.indexOf(view);
        themeDragNewIdx=themeDragOldIdx;
        themeDragState.clear();themeDragTarget.clear();
        for(View sib:themeDragRows){
            if(sib==view)continue;
            sib.animate().cancel();
            themeDragState.put(sib,new float[]{sib.getTranslationY(),0f,0f,0f});
            themeDragTarget.put(sib,new float[]{0f,0f});
        }
        // Lift: slight scale-up, Z for drawing order only (no system
        // shadow - it projects as a rectangle through glass; the
        // drawable's own arc shadow scales with the capsule).
        view.setZ(dp(24));
        if(android.os.Build.VERSION.SDK_INT>=28){
            view.setOutlineAmbientShadowColor(Color.TRANSPARENT);
            view.setOutlineSpotShadowColor(Color.TRANSPARENT);
        }
        haptic(22,175); // one light pulse on lift
        view.animate().cancel();
        view.animate().scaleX(1.03f).scaleY(1.03f).setDuration(170)
            .setInterpolator(new DecelerateInterpolator(1.4f)).start();
        updateThemeDragPosition();
        dragHandler.removeCallbacks(themeDragAutoScroll);
        dragHandler.postDelayed(themeDragAutoScroll,16);
        dragHandler.removeCallbacks(themeDragPhysics);
        dragHandler.postDelayed(themeDragPhysics,16);
        startThemeJiggle();
    }
    void updateThemeDragPosition(){
        if(!themeDragging||themeDragView==null)return;
        float ty=(themeDragLastRawY-themeDragDownRawY)+themeDragComp;
        themeDragView.setTranslationY(ty);
        float center=themeDragStartTop+ty+themeDragView.getHeight()/2f;
        int idx=0;
        for(View sib:themeDragRows){
            if(sib==themeDragView)continue;
            if(center>sib.getTop()+sib.getHeight()/2f)idx++;
        }
        themeDragNewIdx=idx;
        float slot=themeDragView.getHeight();
        if(themeDragView.getLayoutParams() instanceof LinearLayout.LayoutParams){
            LinearLayout.LayoutParams lp=(LinearLayout.LayoutParams)themeDragView.getLayoutParams();
            slot+=lp.topMargin+lp.bottomMargin;
        }
        for(int i=0;i<themeDragRows.size();i++){
            View sib=themeDragRows.get(i);
            if(sib==themeDragView)continue;
            float[] tg=themeDragTarget.get(sib);
            if(tg==null)continue;
            float shift=0;
            if(themeDragOldIdx<themeDragNewIdx&&i>themeDragOldIdx&&i<=themeDragNewIdx)shift=-slot;
            else if(themeDragOldIdx>themeDragNewIdx&&i<themeDragOldIdx&&i>=themeDragNewIdx)shift=slot;
            float sibCenter=sib.getTop()+shift+sib.getHeight()/2f;
            float dist=Math.abs(center-sibCenter);
            float p=Math.max(0f,Math.min(1f,1f-dist/slot));
            p=p*p*(3f-2f*p);
            float dir=sibCenter>=center?1f:-1f;
            tg[0]=shift+dir*p*p*dp(12);
            tg[1]=p;
        }
    }
    void endThemeDrag(boolean cancelled){
        if(!themeDragging||themeDragView==null){themeDragging=false;themeDragView=null;return;}
        final View view=themeDragView;
        themeDragging=false;themeDragView=null;themeDragCandidate=null;
        // v16.79: dropping does NOT stop the jiggle - edit mode
        // continues until a blank tap. Only a forced exit stops it.
        if(!themeEditMode)stopThemeJiggle();
        dragHandler.removeCallbacks(themeDragAutoScroll);
        dragHandler.removeCallbacks(themeDragPhysics);
        themeDragState.clear();themeDragTarget.clear();
        suppressClickUntil=System.currentTimeMillis()+350;
        if(view.getParent()!=null)
            view.getParent().requestDisallowInterceptTouchEvent(false);
        final LinearLayout parent=(LinearLayout)view.getParent();
        // FLIP landing, same as the 流水 drag: remember visual tops,
        // reorder children, animate from old visual spot to the new
        // layout spot with a slight elastic overshoot.
        final HashMap<View,Float> visualTop=new HashMap<>();
        for(View sib:themeDragRows)visualTop.put(sib,sib.getTop()+sib.getTranslationY());
        if(!cancelled&&themeDragNewIdx!=themeDragOldIdx&&parent!=null){
            View target=themeDragRows.get(themeDragNewIdx);
            parent.removeView(view);
            int insertAt=parent.indexOfChild(target);
            if(themeDragNewIdx>themeDragOldIdx)insertAt+=1;
            parent.addView(view,Math.max(0,Math.min(insertAt,parent.getChildCount())));
            if(dragIsAccount)saveAccountOrder(parent);
            else saveThemeOrder(parent);
            hapticTick();
        }
        for(View sib:themeDragRows){
            if(sib!=view){
                sib.animate().cancel();sib.setTranslationY(0f);
                sib.animate().scaleX(1f).scaleY(1f).setDuration(340)
                    .setInterpolator(new OvershootInterpolator(2.2f)).start();
            }
        }
        view.animate().cancel();
        final float fromTop=visualTop.containsKey(view)?visualTop.get(view):view.getTop();
        final ArrayList<View> rowsSnapshot=new ArrayList<>(themeDragRows);
        view.getViewTreeObserver().addOnGlobalLayoutListener(
            new ViewTreeObserver.OnGlobalLayoutListener(){
                public void onGlobalLayout(){
                    view.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                    for(View sib:rowsSnapshot){
                        if(sib==view||!visualTop.containsKey(sib))continue;
                        float dy=visualTop.get(sib)-sib.getTop();
                        if(Math.abs(dy)>1f){
                            sib.setTranslationY(dy);
                            sib.animate().translationY(0f).setDuration(300)
                                .setInterpolator(new OvershootInterpolator(0.9f)).start();
                        }
                    }
                    view.setTranslationY(fromTop-view.getTop());
                    view.animate().translationY(0f).scaleX(1f).scaleY(1f)
                        .setDuration(300)
                        .setInterpolator(new OvershootInterpolator(1.15f))
                        .withEndAction(()->view.setZ(0f)).start();
                }});
        if(parent!=null)parent.requestLayout();
        themeDragRows.clear();
    }
    static final String ORDER_MANUAL=
        "date DESC,sort_order ASC,time DESC,id DESC";

    int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
    GradientDrawable round(int color,float r){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(r*1.5f+8));return g;}
    GradientDrawable strokeRound(int color,float r,int stroke){GradientDrawable g=round(color,r);g.setStroke(dp(1),stroke);return g;}
    TextView tv(String s,float size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.create("sans-serif-medium",Typeface.BOLD));else if(iosTheme()){t.setTypeface(Typeface.create("sans-serif",Typeface.NORMAL));t.setLetterSpacing(-0.01f);}return t;}
    String money(double v){return "¥"+new DecimalFormat("#,##0.00").format(v);}
    // v16.15: deterministic amount fitting for the summary card.
    // Autosize did not shrink on the owner's phone (47sp amounts
    // overlapped and clipped), so measure the real text width with
    // the same bold typeface + letter spacing and pick a size that
    // provably fits the column. Returns sp, capped at maxSp.
    float fitAmountSp(String text,float maxSp,float availDp){
        android.util.DisplayMetrics dm=getResources().getDisplayMetrics();
        float availPx=availDp*dm.density;
        Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setTypeface(Typeface.create("sans-serif-medium",Typeface.BOLD));
        float maxPx=android.util.TypedValue.applyDimension(
            android.util.TypedValue.COMPLEX_UNIT_SP,maxSp,dm);
        paint.setTextSize(maxPx);
        paint.setLetterSpacing(-0.02f);
        float w=paint.measureText(text);
        if(w<=availPx||w<=0)return maxSp;
        float fitted=maxSp*availPx/w;
        return Math.max(13f,(float)Math.floor(fitted*2)/2f); // floor to 0.5sp
    }
    // Percentage with one decimal (90.5%, 3.8%) so small categories stay
    // distinguishable on the donut; trailing .0 trimmed (4%).
    String pctStr(double frac){
        // v16.13: always one decimal (95.7% / 100.0%).
        return String.format(Locale.CHINA,"%.1f%%",frac*100);
    }
    String ym(Calendar c){return String.format(Locale.CHINA,"%04d-%02d",c.get(Calendar.YEAR),c.get(Calendar.MONTH)+1);}
    String todayStr(){return new SimpleDateFormat("yyyy-MM-dd",Locale.CHINA).format(new Date());}
    double sum(String sql,String...args){Cursor c=db.rawQuery(sql,args);double v=c.moveToFirst()?c.getDouble(0):0;c.close();return v;}
    long count(String sql,String...args){Cursor c=db.rawQuery(sql,args);long v=c.moveToFirst()?c.getLong(0):0;c.close();return v;}
    void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    // Haptic feedback (owner-requested; strengthened 2026-12-26 after
    // v9.0's 10ms/low-amplitude ticks were imperceptible on his OnePlus
    // Ace 5 Ultra): full-amplitude short pulses on key taps only -
    // tab/segment switches, category/account picks, save/delete confirm.
    // Nothing on scroll or typing, nothing long enough to feel like a call.
    Vibrator vibrator(){
        try{
            if(android.os.Build.VERSION.SDK_INT>=31){
                VibratorManager vm=(VibratorManager)getSystemService(VIBRATOR_MANAGER_SERVICE);
                return vm!=null?vm.getDefaultVibrator():null;
            }
            return (Vibrator)getSystemService(VIBRATOR_SERVICE);
        }catch(Exception e){return null;}
    }
    void haptic(long ms,int amp){
        try{Vibrator v=vibrator();
            if(v!=null&&v.hasVibrator())
                v.vibrate(VibrationEffect.createOneShot(ms,amp));
        }catch(Exception e){}
    }
    // View-level haptic as a second path, ignoring view/global touch-
    // vibration settings so the pulse lands even if the system toggle
    // for touch feedback is off.
    void viewHaptic(int constant){
        try{View root=getWindow()!=null?getWindow().getDecorView():content;
            if(root!=null)root.performHapticFeedback(constant,
                HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING|
                HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING);
        }catch(Exception e){}
    }
    // Softened again 2026-12-26 at owner's request ("振动反馈再轻微
    // 一点点"): one more small notch down, still clearly perceptible
    // and well above v9.0's imperceptible 10ms/low-amplitude ticks.
    void hapticTick(){haptic(16,155);viewHaptic(HapticFeedbackConstants.KEYBOARD_TAP);}
    // v17.52 (owner: 三处拖拽触感做成单次震动): bottom bar / query
    // segment / record segment drag = ONE pulse per slot change,
    // no second view-haptic path stacked, no extra pulse on release.
    void hapticDragSingle(){haptic(16,155);}
    void hapticConfirm(){
        haptic(28,185);
        viewHaptic(android.os.Build.VERSION.SDK_INT>=30
            ?HapticFeedbackConstants.CONFIRM:HapticFeedbackConstants.CONTEXT_CLICK);
    }
    // One single pulse only (owner: 长按删除振动一下就行) - no waveform,
    // no second view-haptic path stacked on top.
    void hapticDelete(){haptic(25,185);}
    // v16.81 (owner: 记录一笔账的时候能不能有音效): save chime on
    // bill save (add + edit, never delete), fully synthesized locally -
    // no audio file, no network. Respects silent/vibrate mode: skipped
    // unless the ringer is in normal mode.
    // v16.81: owner auditioned several chimes and picked the crisp
    // two-note one (就用这个); parameters below reproduce that exact
    // preview (sound-pay-crisp.wav): 1175Hz then 2350Hz at +0.17s,
    // bright harmonics, tanh soft-clip at 0.72 scale, 0.85s @48kHz.
    private static byte[] saveChimePcm;
    private static byte[] buildSaveChime(){
        int rate=48000,n=(int)(rate*0.85);
        byte[] pcm=new byte[n*2];
        double[] freq={1175.0,2350.0};
        double[] start={0.0,0.17};
        double[] amp={0.50,0.58};
        double[] decay={15.0,5.2};
        for(int i=0;i<n;i++){
            double t=i/(double)rate,v=0;
            for(int k=0;k<2;k++){
                double lt=t-start[k];
                if(lt<0)continue;
                double a=amp[k],d=decay[k],f=freq[k];
                double atk=1.0-Math.exp(-1200.0*lt);
                v+=a*Math.sin(2*Math.PI*f*lt)*Math.exp(-d*lt)*atk;
                v+=a*0.5*Math.sin(2*Math.PI*f*2*lt)*Math.exp(-(d+5)*lt)*atk;
                v+=a*0.25*Math.sin(2*Math.PI*f*3*lt)*Math.exp(-(d+9)*lt);
                v+=a*0.1*Math.sin(2*Math.PI*f*4.2*lt)*Math.exp(-(d+14)*lt);
                if(k==1)v+=a*0.3*Math.sin(2*Math.PI*1175.0*lt)
                    *Math.exp(-(d+2)*lt)*(1.0-Math.exp(-800.0*lt));
            }
            v=Math.tanh(v*1.15)*0.72;
            short sv=(short)(v*32767);
            pcm[i*2]=(byte)(sv&0xFF);pcm[i*2+1]=(byte)((sv>>8)&0xFF);
        }
        return pcm;
    }
    void playSaveSound(){
        // v16.82 fix for "没有声音啊": v16.81 gated on
        // RINGER_MODE_NORMAL (silent on vibrate, the common night-time
        // setting) and routed through USAGE_ASSISTANCE_SONIFICATION,
        // whose volume follows the accessibility/system-sound level
        // and is often 0 on ColorOS. Play on the media stream instead
        // and never gate on ringer mode, so a successful save always
        // sounds at the user's media volume.
        try{
            if(saveChimePcm==null)saveChimePcm=buildSaveChime();
            final byte[] pcm=saveChimePcm;
            new Thread(()->{
                AudioTrack track=null;
                try{
                    try{
                        track=new AudioTrack.Builder()
                            .setAudioAttributes(new AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                                .build())
                            .setAudioFormat(new AudioFormat.Builder()
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(48000)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                .build())
                            .setBufferSizeInBytes(pcm.length)
                            .setTransferMode(AudioTrack.MODE_STATIC)
                            .build();
                        if(track.getState()!=AudioTrack.STATE_INITIALIZED)
                            throw new IllegalStateException("uninitialized");
                    }catch(Exception e){
                        if(track!=null){try{track.release();}catch(Exception e2){}}
                        // Legacy fallback on the music stream.
                        track=new AudioTrack(AudioManager.STREAM_MUSIC,48000,
                            AudioFormat.CHANNEL_OUT_MONO,
                            AudioFormat.ENCODING_PCM_16BIT,pcm.length,
                            AudioTrack.MODE_STATIC);
                    }
                    track.write(pcm,0,pcm.length);
                    track.setVolume(1.0f);
                    track.play();
                    Thread.sleep(1300);
                }catch(Exception e){
                }finally{
                    try{if(track!=null){track.stop();track.release();}}catch(Exception e){}
                }
            }).start();
        }catch(Exception e){}
    }
    // v16.84/v16.86 (owner: 选择年月/选择时间滚轮滑动要有
    // 苹果式音效；选择颜色滑动不要音效): iOS picker-style
    // tick - a very short bright click (res/raw/wheel_tick.wav,
    // 35ms) played through a SoundPool on the media stream each
    // time a date/time wheel crosses an item. The colour list
    // intentionally stays silent.
    // v16.92 (owner: 滑动音效响应及时,不能有延迟): the pool used to
    // be built lazily on the FIRST tick (that tick only warmed it
    // up and stayed silent until the async load landed) and ticks
    // were gated at 40ms here plus 45ms in WheelView, so fast
    // scrolling sounded late/skipped. Now the pool is preloaded in
    // onCreate (and re-ensured when a wheel is built), the gate is
    // one tick per 16ms (one frame), and 8 streams let rapid ticks
    // overlap instead of stealing each other.
    private SoundPool tickPool=null; private int tickSoundId=0;
    private boolean tickLoaded=false; private long lastTickSoundAt=0;
    void ensureTickPool(){
        try{
            if(tickPool!=null)return;
            tickPool=new SoundPool.Builder().setMaxStreams(8)
                .setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()).build();
            tickPool.setOnLoadCompleteListener((pool,id,status)->{
                if(status==0)tickLoaded=true;});
            tickSoundId=tickPool.load(this,R.raw.wheel_tick,1);
        }catch(Exception e){}
    }
    // v16.93 (owner: 滑动音效要伴随触感反馈): sound and haptic
    // fire together in this one call, behind the SAME 16ms gate -
    // previously the haptic had its own 30ms gate in WheelView and
    // was only 6ms/amp70, so some ticks sounded with no pulse and
    // the rest felt late/weak. Every accepted tick now plays the
    // click and pulses 10ms in the same frame, no double pulse.
    void playWheelTick(){
        long now=android.os.SystemClock.uptimeMillis();
        if(now-lastTickSoundAt<16)return;
        lastTickSoundAt=now;
        try{
            if(tickPool==null)ensureTickPool();
            else if(tickLoaded)tickPool.play(tickSoundId,1f,1f,1,0,1f);
        }catch(Exception e){}
        haptic(10,120);
    }
    String ledger(){return "日常账本";}
    LinearLayout.LayoutParams lp(int w,int h){return new LinearLayout.LayoutParams(w,h);}
    LinearLayout.LayoutParams lpw(float weight){return new LinearLayout.LayoutParams(0,-2,weight);}
    void pressAnim(View v){v.setOnTouchListener((view,e)->{
        // iOS press feel (owner 2026-12-26: 全都模仿iOS系统): uniform
        // slight shrink under the finger, spring back with a whisper of
        // overshoot. The old jelly squash (1.045 x 0.93, then inverse,
        // 540ms total) visibly deformed text and read as lag.
        if(e.getAction()==MotionEvent.ACTION_DOWN){
            view.animate().cancel();
            view.animate().scaleX(0.988f).scaleY(0.972f).setDuration(90) // v17.73 iOS press squash
                .setInterpolator(new DecelerateInterpolator(1.6f)).start();
        }else if(e.getAction()==MotionEvent.ACTION_CANCEL){
            // v15.3: ACTION_CANCEL = a ScrollView intercepted the gesture
            // (user started scrolling). Reset in THIS frame with no
            // animation: the old overshoot spring-back ran while the
            // list scrolled, scaling the translucent card past 1.0 over
            // its neighbours = double-text 叠影 in his videos.
            view.animate().cancel();
            view.setScaleX(1f);view.setScaleY(1f);view.setAlpha(1f);
        }else if(e.getAction()==MotionEvent.ACTION_UP){
            view.animate().cancel();
            // No overshoot past 1.0: a translucent card scaled >1
            // overlaps neighbours and their text shows through.
            view.animate().scaleX(1f).scaleY(1f).setDuration(240)
                .setInterpolator(new IosSpring(0.78f,12f)).start(); // v17.73 spring release
        }
        return false;});}
    // ---------- Liquid Glass (iOS 26 style) ----------
    // Live scroll physics: glass is a physical layer over a fixed light source
    // and a parallax backdrop. As a card moves on screen its sampled backdrop
    // tint, sheen position and rim-light angle all change with its real
    // position; while scrolling, light lags behind the motion (velocity).
    // Open-source liquid-glass technique applied here (own implementation,
    // no code copied): SDF edge refraction + dispersion + angle-faded rim
    // specular, as in Kyant0/AndroidLiquidGlass (Apache-2.0) and
    // QWEA0/Liquid-Glass-Android (MIT). See README.md for attribution.
    static Object glassShader=null; // RuntimeShader via reflection (API 33+)
    static boolean glassShaderFailed=false;
    static final String GLASS_AGSL=
        "uniform float2 uSize; uniform float uRad; uniform float2 uLight;"+
        "half4 main(float2 p){"+
        " float2 c=uSize*0.5;"+
        " float2 q=abs(p-c)-(c-float2(uRad));"+
        " float d=length(max(q,float2(0.0)))+min(max(q.x,q.y),0.0)-uRad;"+
        " float rim=smoothstep(-20.0,-2.0,d)*(1.0-smoothstep(-2.0,0.5,d));"+
        " float2 n=normalize(p-c+float2(0.001,0.001));"+
        " float spec=pow(max(dot(n,normalize(uLight)),0.0),3.0);"+
        " float glow=exp(-abs(d+11.0)/15.0)*0.20*(0.4+0.6*spec);"+
        " float a=min(rim*(0.22+0.78*spec)+glow,0.85);"+
        " half3 col=half3(0.72+0.28*n.x,0.86,1.0-0.22*n.x);"+
        " return half4(col*a,a);}";
    static float glassVel=0f;      // px/frame, smoothed, decays after scroll stops
    static float glassScrollY=0f;  // current page scroll offset
    static int blendCol(int a,int b,float t){
        int aa=(a>>>24),ar=(a>>16)&255,ag=(a>>8)&255,ab=a&255;
        int ba=(b>>>24),br=(b>>16)&255,bg=(b>>8)&255,bb=b&255;
        return ((int)(aa+(ba-aa)*t)<<24)|((int)(ar+(br-ar)*t)<<16)
              |((int)(ag+(bg-ag)*t)<<8)|(int)(ab+(bb-ab)*t);}
    void invalidateGlass(View v){
        v.invalidate();
        if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;
            for(int i=0;i<g.getChildCount();i++)invalidateGlass(g.getChildAt(i));}}
    // Perf (v10.6): decay only ticks the velocity value; it must NOT
    // invalidate the whole page tree every frame - that forced every
    // glass card to redraw (5 gradients each) at 60fps while scrolling
    // and was the main scroll-jank source. One refresh when motion ends
    // re-aims the sheens at their resting positions.
    final Runnable glassDecay=new Runnable(){public void run(){
        // v15.6: decay the velocity value only. The old settle
        // handler recursively invalidated the WHOLE page tree
        // 120ms after scrolling stopped, forcing every glass card
        // to redraw in one frame = 分析页滚动后卡顿/重叠帧. Cards
        // already redraw while they move; resting sheens do not
        // need a full-page repaint.
        glassVel*=0.70f;
        if(Math.abs(glassVel)<1.2f){glassVel=0f;return;}
        if(content!=null)content.postDelayed(this,16);}};
    class GlassDrawable extends Drawable{
        float radius; int[] fill; int tint; float glow=0,glowX=0,glowY=0;
        boolean cardStyle=false; // owner 2026-12-26: 卡片圆角23px，白色半透明描边
        boolean noFrost=false; // v13.5: 明细灰色汇总卡恢复深灰蓝液态玻璃原样
        GlassDrawable asNoFrost(){noFrost=true;return this;}
        boolean deepTint=false; // v13.5: 删除确认深红不泛白变粉
        GlassDrawable asDeepTint(){deepTint=true;capsule=true;return this;}
        boolean capsule=false; // v14.3: only capsules follow 透明度滑杆
        GlassDrawable asCapsule(){capsule=true;return this;}
        int capGroup=-1; // v14.4: 保存/删除/选中/＋ own transparency
        GlassDrawable asCapGroup(int g){capsule=true;capGroup=g;return this;}
        GlassDrawable asCard(){cardStyle=true;radius=dp(23);return this;}
        // Perf (v11.4): dialog category/account circles use simple
        // glass (body gradient + rim only, 2 layers instead of 6).
        // The full 6-layer stack x ~17 circles made the 修改记录
        // dialog's first raster (and every keyboard-resize redraw)
        // drop frames hard. Body+rim still reads as liquid glass.
        boolean simple=false;
        GlassDrawable asSimple(){simple=true;return this;}
        boolean opaque=false; // v15.3: dialog body, alpha forced 0xFF
        GlassDrawable asOpaque(){opaque=true;return this;}
        // v16.5: while a record card is lifted for drag-reorder, no
        // white rim stroke and no top sheen highlight - the owner
        // saw a bright white frame around the dragged card and asked
        // for shadow only. Fill stays the normal translucent glass.
        boolean plainEdge=false;
        // v16.47 (owner 2026-12-26): 长按拖拽放下时卡片突然
        // 亮一下 - plainEdge used to flip off in ONE frame at
        // landing end, so the white top sheen + rim stroke
        // popped back instantly. edgeFade 0..1 scales sheen/rim
        // alpha so they fade out on lift and back in across
        // the landing animation, matching the resting card.
        float edgeFade=1f;
        // v16.34 (owner 2026-12-26): 不要渐变色了，搞玻璃散射
        // 颜色的效果 - the diagonal theme gradient read as
        // coloured on the left, colourless on the right. Cards
        // (record rows included) now use ONE uniform translucent
        // frosted fill with a slight theme tint, so the aurora
        // backdrop scatters through the whole card evenly; the
        // glass feel comes from translucency + top sheen +
        // even rim highlight, never a left/right colour ramp.
        boolean rowGrad=false;
        GlassDrawable asRowGrad(){rowGrad=true;return this;}
        // v16.32 (owner 2026-12-26): 彩蛋关闭胶囊渐变要明显 -
        // fill[0..2] are used verbatim as the diagonal gradient
        // stops (theme 主色 deep -> mid -> 撞色 deep), instead of
        // the near-solid deepTint derivation that read as flat.
        boolean strongGrad=false;
        GlassDrawable asStrongGrad(){strongGrad=true;deepTint=true;capsule=true;return this;}
        // v16.69 (owner: 液态玻璃效果呢 + 和其他页面的ui一样):
        // NO easter-only special edge mode. The v16.68 special
        // edge (edgeScale 0.38 + dim rim) flattened the easter
        // egg into a plain pink-white card. Easter dialog + 关闭
        // capsule now use exactly the same GlassDrawable /
        // LiquidGlass parameters as every other page/dialog.
        // v16.41 (owner 2026-12-26): ＋按钮整体颜色恢复原来
        // 那样 - the v16.39/40 transparent-glass disc is gone;
        // back to the original solid theme-colour circle with
        // a white ＋, details cleaned up (smooth round arc,
        // soft round shadow, no white edge/halo/facets).
        // Drawn only with ovals and gradients (no
        // clipPath/BlurMaskFilter facets).
        boolean fabSolid=false;
        boolean flatShadow=false; // v17.32 pixel tab bar: no offset slab
        GlassDrawable asFlatShadow(){flatShadow=true;return this;}
        boolean fineCalBorder=false; // v17.44 California easter: single refined gradient hairline
        GlassDrawable asFineCalBorder(){fineCalBorder=true;return this;}
        // v17.103 (owner: 第一主题等距、其他主题看起来不等距):
        // segment track only. Geometry was already identical in
        // every theme (50dp track / 44dp pill / 3dp gaps), but the
        // liquid shader paints a top sheen band + bottom caustic
        // and the rim is a diagonal gradient, so on pale themes
        // the top edge washed into the backdrop while the bottom
        // edge stayed defined - the visible boundary moved and
        // the gaps read unequal. Track style draws ONE symmetric
        // boundary in every theme: same inset, same uniform
        // stroke all round, top/bottom fill stops identical.
        boolean trackStyle=false;
        GlassDrawable asTrack(){trackStyle=true;return this;}
        GlassDrawable asFabSolid(){fabSolid=true;capsule=true;capGroup=CAP_FAB;return this;}
        // Shader cache: draw() used to allocate 5-6 new gradients per
        // card per frame. Keyed by size + computed colours + quantised
        // light phase/velocity, so steady-state redraws allocate zero.
        long shKey=Long.MIN_VALUE;
        Shader fpSh,sheenSh,diffuseSh,bounceSh,domeSh,specSh,rimSh,milkSh,frostHiSh,frostLoSh;
        Shader blobSh1,blobSh2,blobSh3,blobSh4; // v16.42 diffuse blobs
        Paint fp=new Paint(Paint.ANTI_ALIAS_FLAG), sp=new Paint(Paint.ANTI_ALIAS_FLAG), hp=new Paint(Paint.ANTI_ALIAS_FLAG);
        // Reused scratch objects: draw() runs for nearly every card, so
        // allocating paints/rects per draw fed GC pauses mid-animation.
        final Paint sheenP=new Paint(Paint.ANTI_ALIAS_FLAG), diffuseP=new Paint(Paint.ANTI_ALIAS_FLAG),
            bounceP=new Paint(Paint.ANTI_ALIAS_FLAG), domeP=new Paint(Paint.ANTI_ALIAS_FLAG),
            specP=new Paint(Paint.ANTI_ALIAS_FLAG);
        final RectF rfTmp=new RectF(), sfTmp=new RectF(); final int[] locTmp=new int[2];
        GlassDrawable(float r,int[] fill,int tint){
            radius=dp(r*1.5f+8); // large arc / pill corners everywhere
            this.fill=(fill!=null&&fill.length>=2)?fill:new int[]{0x73FFFFFF,0x59FFFFFF};
            this.tint=tint;
            sp.setStyle(Paint.Style.STROKE);sp.setStrokeWidth(Math.max(1f,dp(1)*0.9f));}
        public void draw(Canvas c){
            Rect b=getBounds(); if(b.width()<=0||b.height()<=0)return;
            RectF rf=rfTmp; rf.set(b.left+0.5f,b.top+0.5f,b.right-0.5f,b.bottom-0.5f);
            float rad=Math.min(radius,Math.min(b.width(),b.height())/2f);
            if(fabSolid){drawFabSolid(c,b);return;}
            if(trackStyle){drawTrack(c,b,rad);return;} // v17.103 unified track boundary, all themes
            boolean circle=Math.abs(b.width()-b.height())<=2&&rad>=Math.min(b.width(),b.height())/2f-1.5f;
            // v17.29: pixel surfaces are stepped square tiles (even
            // category circles); cartoon surfaces keep bubble arcs.
            // Both reserve a few dp at right/bottom for a hard offset
            // shadow inside the bounds, so ancestors never clip it.
            RectF shadowRf=null;
            if(pixelTheme()||cartoonTheme()){
                if(pixelTheme()){rad=Math.min(rad,dp(circle?7:4));circle=false;}
                // v17.39 (owner: 所有胶囊卡片阴影不要重叠, 边框不要
                // 重叠): no offset shadow slab at all - it read as a
                // second capsule/card behind the first. Visible rect
                // is the full bounds; single outline below.
            }
            int[] safeFill=(fill!=null&&fill.length>=2)?fill:new int[]{0xB8FFFFFF,0x8CEAF4FF};
            // IMPORTANT: never Path/clipPath/BlurMaskFilter here. On hardware-
            // accelerated canvas those tessellate a circle into straight
            // facets - the white hexagon/octagon seen inside round buttons.
            // Everything below is drawn directly as drawOval/drawRoundRect
            // with gradient shaders, which stay perfectly smooth.
            // No shadow under circular icons (owner request).
            // Pure solid glass body (reference iOS 26): one flat translucent
            // colour, no internal arc/ring/specular lines. The glass feel
            // comes from translucency + a soft top sheen gradient that fades
            // out (a gradient, never a drawn line) + the rim edge below.
            // --- real position on screen drives the optics ---
            // v15.8: optics are position/velocity independent. The old
            // phase sampled getLocationInWindow() on every draw and
            // shifted tint/rim with scroll velocity, so cards changed
            // shade mid-scroll and redraws never matched the cached
            // shaders (rim shift was not in the cache key) = the
            // double-edge/double-text look while scrolling. Fixed
            // phase = same light 3-layer glass, zero per-scroll work.
            float phaseX=0.5f,phaseY=0.5f;
            float vel=0f;
            // backdrop sampled at this position (rainbow gradient):
            // blue top-left -> violet top-right -> pink middle ->
            // yellow-green bottom-left -> orange bottom-right
            int topC=blendCol(0xFFDFF3FD,0xFFE9E0FB,phaseX);
            int botC=blendCol(0xFFEAF3D8,0xFFFDEBD2,phaseX);
            int sample=phaseY<0.5f?blendCol(topC,0xFFFBE0EC,phaseY*2f)
                                   :blendCol(0xFFFBE0EC,botC,(phaseY-0.5f)*2f);
            if(darkTheme())sample=0xFF161C29; // v16.99 night backdrop
            if(iosTheme())sample=0xFFFFDCEC; // v17.27 加州梦幻粉紫 tint sampled by glass
            if(pixelTheme())sample=0xFF101A3A;
            if(cartoonTheme())sample=0xFFFFF3D6;
            int base=safeFill[Math.min(1,safeFill.length-1)];
            float lum=(((base>>16)&255)*0.3f+((base>>8)&255)*0.59f+(base&255)*0.11f)/255f;
            // v13.2: saturated tint glass (blue 保存/胶囊/新增账户/+,
            // red 删除) keeps its depth - the old 45% white bodyHi +
            // milk wash turned it pastel pink / pale blue, lighter
            // than the segment pill in the same UI. Far less white
            // here; frosted grain + 顶部高光 below still sell 毛玻璃.
            int mx0=Math.max((base>>16)&255,Math.max((base>>8)&255,base&255));
            int mn0=Math.min((base>>16)&255,Math.min((base>>8)&255,base&255));
            boolean saturated=(mx0-mn0)>70&&lum>=0.25f;
            // light glass picks up backdrop colour; dark/saturated glass much less
            int body=blendCol(base,sample,deepTint?0f:(saturated?0.05f:(lum>0.75f?0.38f:(lum>0.4f?0.18f:0.07f))));
            boolean darkGlass=lum<0.35f&&!saturated;
            int bodyHi=blendCol(body,0xFFFFFFFF,deepTint?0.04f:(saturated?(circle?0.30f:0.20f):(circle?0.68f:(darkGlass?0.14f:0.45f))));
            int bodyLo=deepTint?blendCol(body,0xFF000000,0.18f)
                              :(circle?blendCol(blendCol(body,sample,saturated?0.10f:0.30f),0xFF24304D,0.22f)
                              :blendCol(body,sample,saturated?0.08f:0.25f));
            boolean scatter=false; // v16.34 glass-scatter card
            boolean gradCard=false; // v16.38 deepened gradient stops
            if(strongGrad&&safeFill.length>=3){
                // v16.32: verbatim diagonal stops (彩蛋关闭胶囊),
                // no backdrop-sample wash diluting the gradient.
                bodyHi=0xFF000000|safeFill[0];
                body=0xFF000000|safeFill[1];
                bodyLo=0xFF000000|safeFill[2];
                // v16.73 (owner: 彩蛋边缘和流水卡一样): join the
                // flow-card scatter/diffuse path so the rim stroke
                // (uniform theme-white, hairline 0.7dp @ alpha150
                // on the liquid path), diffuse refraction tint and
                // edgeScale=1 rim/refraction band are the exact
                // record-row parameters. Fill stops stay vivid
                // theme gradient for white-text contrast.
                scatter=true; gradCard=true;
            }else if((rowGrad||cardStyle)&&!circle){
                // v16.34 (owner 2026-12-26): 不要渐变色，玻璃
                // 散射颜色 - ONE uniform translucent frosted
                // fill for the whole card (slight 主色/撞色
                // average tint mixed toward white), so the
                // aurora backdrop scatters through evenly
                // instead of a diagonal ramp that is coloured
                // on the left and colourless on the right.
                // Each surface keeps its own alpha (dialogs
                // stay near-opaque, record rows ~67%); the
                // dark summary card keeps its deep base with
                // the same uniform theme tint mixed in.
                // Flat fill = no gradient shader at all, so
                // scroll cost drops, never rises.
                int themeMid=blendCol(accent(),clash(),0.5f);
                if(cartoonTheme()){
                    // v17.30 (owner screenshot): account capsules
                    // turned grey-brown - cream FFE9B8 tripped the
                    // saturated test and fell into the dark-summary
                    // path, mixing blue accent + red clash into mud.
                    // Cartoon light surfaces are clean cream; the
                    // saturated summary keeps its own blue stops.
                    int ga2=rowGrad?0xF2:Math.max(body>>>24,0xF2);
                    if(lum>0.6f){
                        bodyHi=alphaC(0xFFFFFFFF,ga2);
                        body=alphaC(0xFFFFF8E7,ga2);
                        bodyLo=alphaC(0xFFFFEAF2,ga2);
                    }else{
                        bodyHi=alphaC(safeFill[0],ga2);
                        body=alphaC(safeFill[1],ga2);
                        bodyLo=alphaC(safeFill[2],ga2);
                    }
                    gradCard=true;
                }else if(darkGlass||saturated){
                    // v16.42: dark summary keeps deep base, with
                    // faint diffuse 主色/撞色 micro-glow blobs.
                    int uni=alphaC(blendCol(body,
                        mixC(themeMid,0xFF000000,0.50f),0.25f),body>>>24);
                    bodyHi=alphaC(mixC(accent(),0xFF000000,0.45f),0x59);
                    bodyLo=alphaC(mixC(clash(),0xFF000000,0.45f),0x59);
                    body=uni; gradCard=true;
                }else{
                    // v16.38 (owner 2026-12-26): 我的意思是他们
                    // 的渐变颜色，不是他们的整体颜色 - v16.37
                    // deepened the whole card; instead the
                    // GRADIENT stops go deeper: 主色 deep at one
                    // end, 撞色 deep at the other (both ends
                    // coloured, never left-coloured/right-blank),
                    // a bright near-white mid stop compensates so
                    // overall card brightness returns to about
                    // the v16.36 level. Glass-scatter feel kept
                    // via translucency + top sheen + even rim.
                    int ga=rowGrad?0xAA:(body>>>24);
                    // v16.41 (owner 2026-12-26): 渐变稍微浅一点 -
                    // end stops one notch paler (more white mix,
                    // lower saturation floor/cap); mid stop and
                    // value floor unchanged, so overall card
                    // brightness and text contrast stay put.
                    float wm=rowGrad?0.74f:0.78f;
                    float sMin=rowGrad?0.22f:0.20f;
                    float sMax=rowGrad?0.38f:0.35f;
                    float vMin=rowGrad?0.92f:0.93f;
                    if(pixelTheme()){
                        int pa=Math.max(ga,0xD9);
                        bodyHi=alphaC(0xFF1B2A52,pa);
                        body=alphaC(0xFF16213F,pa);
                        bodyLo=alphaC(0xFF101A3A,pa); // v17.32 was teal-green, dialog read all-green
                    }else if(iosTheme()){ // v17.27 加州 warm sand translucent glass
                        bodyHi=alphaC(0xFFFFF5FA,ga);
                        body=alphaC(0xFFFFEAD9,ga);
                        bodyLo=alphaC(0xFFD6F2EE,ga);
                    }else{
                    bodyHi=alphaC(gradStopC(accent(),wm,sMin,sMax,vMin),ga);
                    body=alphaC(mixC(themeMid,0xFFFFFFFF,
                        rowGrad?0.87f:0.88f),ga);
                    bodyLo=alphaC(gradStopC(clash(),wm,sMin,sMax,vMin),ga);
                    }
                    gradCard=true;
                }
                scatter=true;
            }
            // v14.3 透明度: capsules only - cards/dialogs/tab bar
            // (capsule=false) always draw at full tuned opacity.
            float opF=capsule?capsuleOpacityFor(capGroup):1f;
            bodyHi=scaleAlpha(bodyHi,opF);body=scaleAlpha(body,opF);bodyLo=scaleAlpha(bodyLo,opF);
            if(opaque){bodyHi|=0xFF000000;body|=0xFF000000;bodyLo|=0xFF000000;}
            // v15.9 anti-smear floor: every glass body (cards,
            // rows, capsules, dark summary, tab bar) paints at
            // >=92% opacity. The old fills landed at ~59-76%
            // (glass base alpha 0x80 blended toward the backdrop
            // sample), so while anything moved - scroll, dialog
            // zoom, tab switch, drag - the previous frame's text
            // showed through the translucent card as a double
            // image; still frames looked perfect. Light colours
            // and rim/sheen stay; only the see-through goes.
            // v16.0: NO opaque floor. v8.8 (owner-confirmed丝滑)
            // drew translucent glass (fill alpha 0x66-0x8C) over a
            // static aurora and never smeared; the v15.9 floor only
            // made every card a heavier opaque repaint. Translucency
            // returns, motion cost goes back to v8.8 levels.
            long key=((long)b.width()<<48)^((long)b.height()<<32)
                ^(bodyHi*31L+body)*31L+bodyLo
                ^(cardStyle?0x5a5aL:0)^(rowGrad?0x4d4dL:0)^(simple?0x3c3cL:0)^(noFrost?0x6b6bL:0)^(deepTint?0x7c7cL:0)
                ^((long)((capsule?capTrans(capGroup<0?0:capGroup):0f)*100)<<24)
                ^((long)(capGroup+2)<<40);
            boolean cacheHit=key==shKey;
            if(!cacheHit){shKey=key;
                // v16.38: gradient cards paint their deepened
                // 主色->bright mid->撞色 gradient; only the flat
                // dark summary card paints without a shader.
                // v16.42 (owner 2026-12-26): 做弥散渐变色 -
                // cards are no longer a diagonal linear ramp.
                // Three large soft radial colour blobs (主色
                // top-left, 撞色 bottom-right, theme-mid top-
                // right) diffuse into each other over a bright
                // base, no hard boundary, no straight gradient
                // feel. Shaders cached by size+colours, so
                // scrolling only replays 3 round-rect fills.
                if(gradCard){
                    fpSh=null;
                    float W=b.width(),H=b.height();
                    // v16.57: radius from the diagonal so tall
                    // cards are covered top to bottom (the old
                    // max(W,H)*0.78 left the bottom-left of tall
                    // asset cards outside every blob = grey).
                    float R=(float)Math.hypot(W,H)*0.80f;
                    int a1=bodyHi>>>24,a2=bodyLo>>>24;
                    int midC=blendCol(bodyHi,bodyLo,0.5f);
                    int a3=(int)(((a1+a2)/2)*0.7f);
                    blobSh1=new RadialGradient(b.left+W*0.16f,b.top+H*0.10f,R,
                        new int[]{bodyHi,alphaC(bodyHi,(int)(a1*0.42f)),alphaC(bodyHi,0)},
                        new float[]{0f,0.55f,1f},Shader.TileMode.CLAMP);
                    blobSh2=new RadialGradient(b.left+W*0.86f,b.top+H*0.95f,R,
                        new int[]{bodyLo,alphaC(bodyLo,(int)(a2*0.42f)),alphaC(bodyLo,0)},
                        new float[]{0f,0.55f,1f},Shader.TileMode.CLAMP);
                    blobSh3=new RadialGradient(b.left+W*0.78f,b.top+H*0.05f,R*0.72f,
                        new int[]{alphaC(midC,a3),alphaC(midC,(int)(a3*0.4f)),alphaC(midC,0)},
                        new float[]{0f,0.55f,1f},Shader.TileMode.CLAMP);
                    // v16.57: fourth blob bottom-left so the
                    // whole card height carries theme colour,
                    // no grey-white bottom on tall cards.
                    int a4=(int)(((a1+a2)/2)*0.85f);
                    blobSh4=new RadialGradient(b.left+W*0.14f,b.top+H*0.92f,R*0.85f,
                        new int[]{alphaC(midC,a4),alphaC(midC,(int)(a4*0.45f)),alphaC(midC,0)},
                        new float[]{0f,0.55f,1f},Shader.TileMode.CLAMP);
                }else{
                    fpSh=(scatter)?null:new LinearGradient(b.left,b.top,b.right,b.bottom,
                        new int[]{bodyHi,body,bodyLo},new float[]{0f,0.5f,1f},Shader.TileMode.CLAMP);
                    blobSh1=blobSh2=blobSh3=blobSh4=null;
                }
                sheenSh=null;diffuseSh=null;bounceSh=null;domeSh=null;specSh=null;rimSh=null;milkSh=null;frostHiSh=null;frostLoSh=null;}
            // v16.66 (owner: 液态玻璃运用到全部UI): every glass
            // surface (cards, rows, dialogs, tab bar, capsules,
            // circles, dark summary) draws through the Kyant AGSL
            // liquid-glass shader on API 33+; the gradient stack
            // below is the pre-33 / shader-failure fallback.
            if(shadowRf!=null&&edgeFade>0.01f){
                fp.setShader(null);fp.setStyle(Paint.Style.FILL);
                fp.setColor(pixelTheme()?0xFF050816:0xFF20242B);
                if(cartoonTheme()){
                    // v17.30: two faint offset layers instead of one
                    // solid slab - soft sticker lift, no double outline
                    fp.setAlpha((int)(edgeFade*26));
                    if(circle)c.drawOval(shadowRf,fp);
                    else c.drawRoundRect(shadowRf,rad,rad,fp);
                    RectF sh2=new RectF(shadowRf.left+dp(0.5f),shadowRf.top+dp(0.5f),
                        shadowRf.right-dp(0.5f),shadowRf.bottom-dp(0.5f));
                    fp.setAlpha((int)(edgeFade*34));
                    if(circle)c.drawOval(sh2,fp);
                    else c.drawRoundRect(sh2,rad,rad,fp);
                }else{
                    // v17.32 (owner: 新增账户重叠感): that capsule's
                    // hard slab was a near-solid second capsule.
                    // Faint + inset so it reads as lift, not overlap.
                    boolean softSlab=pixelTheme()&&capGroup==CAP_ADDACC;
                    fp.setAlpha((int)(edgeFade*(softSlab?64:210)));
                    RectF sr2=softSlab?new RectF(shadowRf.left+dp(1),shadowRf.top+dp(1.5f),
                        shadowRf.right-dp(1.5f),shadowRf.bottom-dp(2f)):shadowRf;
                    if(circle)c.drawOval(sr2,fp);
                    else c.drawRoundRect(sr2,rad,rad,fp);
                }
                fp.setAlpha(255);
            }
            boolean liquid=false;
            if(android.os.Build.VERSION.SDK_INT>=33){
                float tintA=opaque?1f:((body>>>24)/255f);
                try{liquid=LiquidGlass.drawSurface(c,fp,rf,rad,
                    bodyHi,body,bodyLo,tintA,gradCard,darkGlass,edgeFade,
                    iosTheme()?0xFFFFE3CC:(cartoonTheme()?0xFFFFF6E0:(pixelTheme()?0xFF16213F:tintC(0.93f))),
                    iosTheme()?0xFFD9F0EE:(cartoonTheme()?0xFFFFEAF2:(pixelTheme()?0xFF101A3A:tintC(0.84f))),
                    iosTheme()?0xFFFF7A45:(cartoonTheme()?0xFFFFF3D6:(pixelTheme()?0xFF2456A6:accent())),
                    iosTheme()?0xFF12A5B4:(cartoonTheme()?0xFFFFE3EC:(pixelTheme()?0xFF5B3FA8:clash())),dp(1),
                    1f);}
                catch(Throwable t){liquid=false;}
                fp.setColor(0xFFFFFFFF);fp.setShader(null);
            }
            if(!liquid){
            fp.setShader(fpSh);
            if(scatter)fp.setColor(body);
            if(circle)c.drawOval(rf,fp);else c.drawRoundRect(rf,rad,rad,fp);
            fp.setShader(null);
            if(gradCard&&blobSh1!=null){
                Paint bl=diffuseP;
                bl.setShader(blobSh1);c.drawRoundRect(rf,rad,rad,bl);
                bl.setShader(blobSh2);c.drawRoundRect(rf,rad,rad,bl);
                bl.setShader(blobSh3);c.drawRoundRect(rf,rad,rad,bl);
                if(blobSh4!=null){bl.setShader(blobSh4);c.drawRoundRect(rf,rad,rad,bl);}
                bl.setShader(null);
            }
            // v15.7 light UI (owner authorised 回到早期轻盈): body
            // gradient + ONE top highlight + rim = 3 layers. The
            // v13.1 stack (sheen/diffuse radial/bounce/milk/grain/
            // frostHi/frostLo/dome/spec, ~8 full-area fills per card)
            // made every dialog zoom/scroll frame repaint the whole
            // tree = 关闭/取消卡顿 that v15.2-v15.6 could not cure.
            if(!simple&&edgeFade>0.01f){
                int hiA=scatter?(darkGlass?0x26:0x59):(strongGrad?0x2E:(deepTint?0x14:(darkGlass?0x26:(saturated?0x30:0x59)))); // v16.73 scatter sheen = flow card
                if(sheenSh==null)sheenSh=new LinearGradient(0,b.top,0,b.top+b.height()*0.42f,
                    new int[]{(hiA<<24)|0xFFFFFF,0x00FFFFFF},
                    null,Shader.TileMode.CLAMP);
                Paint hi=sheenP; hi.setShader(sheenSh);
                hi.setAlpha((int)(edgeFade*255f));
                if(circle)c.drawOval(rf,hi);else c.drawRoundRect(rf,rad,rad,hi);
                hi.setShader(null); hi.setAlpha(255);
            }
            } // end !liquid fallback body
            // rim light: one thin bright edge line, angle-faded (bright top-left,
            // dimmer bottom), the signature iOS 26 edge highlight.
            // v16.5: skipped entirely while plainEdge (drag lift) -
            // shadow only, no white highlight frame.
            // v16.47: edgeFade scales rim alpha (see field).
            if(edgeFade<=0.01f)return;
            // v16.70: liquid shader already paints specular rim;
            // the stroke on top is now a hairline definition only
            // (was full white rim over shader rim = thick white frame).
            sp.setStrokeWidth(liquid?Math.max(0.8f,dp(1)*0.7f)
                :(cardStyle?Math.max(1f,dp(1)):Math.max(1.1f,dp(1)*1.15f)));
            float rimShiftX=(phaseX-0.5f)*b.width()*0.6f;
            float rimShiftY=(phaseY-0.5f)*b.height()*0.6f-vel*0.7f;
            // Cards: white translucent stroke (~40-60% alpha, brighter
            // top-left). Other glass keeps the near-opaque rim highlight.
            // v13.1: 白色半透明描边 on all glass (was near-opaque
            // rim off-card); circles keep a slightly stronger edge
            // so category/account rings stay defined.
            if(scatter){
                // v16.34: even rim all the way round - one
                // uniform theme-tinted white edge highlight,
                // no brighter-left/dimmer-right ramp.
                sp.setShader(null);
                sp.setColor(iosTheme()?0x4D8A5A3B // v17.27 加州 warm separator
                    :alphaC(mixC(blendCol(accent(),clash(),0.5f),
                    0xFFFFFFFF,0.42f),darkGlass?0x66:0x99));
            }else{
                int[] rimCols=circle
                    ?new int[]{0xE6FFFFFF,0xB3FFFFFF,0x99FFFFFF,0xCCFFFFFF}
                    :new int[]{0xB3FFFFFF,0x8CFFFFFF,0x73FFFFFF,0x99FFFFFF};
                if(rimSh==null)rimSh=new LinearGradient(b.left+rimShiftX,b.top+rimShiftY,
                    b.right-rimShiftX,b.bottom-rimShiftY,
                    rimCols,
                    new float[]{0f,0.35f,0.75f,1f},Shader.TileMode.CLAMP);
                sp.setShader(rimSh);
            }
            RectF sf=sfTmp; sf.set(rf.left+sp.getStrokeWidth()/2,rf.top+sp.getStrokeWidth()/2,
                               rf.right-sp.getStrokeWidth()/2,rf.bottom-sp.getStrokeWidth()/2);
            sp.setAlpha((int)(edgeFade*(liquid?150f:255f)));
            // v17.39: pixel/cartoon get ONE border (the outline
            // below); drawing the white rim too = double border.
            if(fineCalBorder){
                // v17.44 (owner: 加州彩蛋弹窗边框不够细致): ONE continuous
                // concentric hairline replacing the shader+stroke double
                // arc (same radius on the inset rect was not concentric,
                // bottom edge read as two lines). Sunset peach at top
                // melting to Pacific teal at bottom, radius shrinks by
                // the inset so the arc parallels the body edge exactly.
                sp.setShader(new LinearGradient(0,rf.top,0,rf.bottom,
                    new int[]{0xCCFFD9C2,0x99FF9E7A,0x8012A5B4,0xB30E7C86},
                    new float[]{0f,0.38f,0.72f,1f},Shader.TileMode.CLAMP));
                sp.setStrokeWidth(Math.max(1f,dp(1)*0.85f));
                float fi=sp.getStrokeWidth()/2f;
                RectF ff=new RectF(rf.left+fi,rf.top+fi,rf.right-fi,rf.bottom-fi);
                float frad=Math.max(0f,rad-fi);
                sp.setAlpha((int)(edgeFade*255f));
                c.drawRoundRect(ff,frad,frad,sp);
                // faint inner refraction hairline, concentric, 1.5dp in
                sp.setShader(null);sp.setColor(0x40FFFFFF);
                sp.setStrokeWidth(Math.max(0.7f,dp(1)*0.5f));
                float ii=dp(1.5f);
                RectF inf=new RectF(rf.left+ii,rf.top+ii,rf.right-ii,rf.bottom-ii);
                c.drawRoundRect(inf,Math.max(0f,rad-ii),Math.max(0f,rad-ii),sp);
                sp.setAlpha(255);
            }else if(!pixelTheme()&&!cartoonTheme()){
                if(circle)c.drawOval(sf,sp);else c.drawRoundRect(sf,rad,rad,sp);}
            sp.setAlpha(255);
            if(pixelTheme()||cartoonTheme()){
                sp.setShader(null);sp.setStyle(Paint.Style.STROKE);
                sp.setStrokeWidth(dp(pixelTheme()?1.6f:1.6f)); // v17.32 thinner, less neon
                sp.setColor(pixelTheme()?((saturated&&capGroup!=CAP_ADDACC)?0xFF07101F:0xFF2F9E7E):0xFF20242B); // v17.41 新增账户边框同其他胶囊青绿描边
                sp.setAlpha((int)(edgeFade*255f));
                float inset=sp.getStrokeWidth()/2f;
                RectF of=new RectF(rf.left+inset,rf.top+inset,rf.right-inset,rf.bottom-inset);
                if(circle)c.drawOval(of,sp);else c.drawRoundRect(of,rad,rad,sp);
                sp.setAlpha(255);
            }
        }
        // v17.103 segment track: identical drawing boundary in
        // every theme. Fill keeps the theme tint but is vertically
        // symmetric (top stop == bottom stop, no top sheen band /
        // bottom caustic), and the edge is ONE uniform stroke
        // inset by exactly half its width on all four sides with
        // a concentric radius - so the perceived border sits at
        // the same place top and bottom in dark, pale, pixel and
        // cartoon themes alike, and the 3dp pill gaps read equal.
        void drawTrack(Canvas c,Rect b,float rad){
            float r=pixelTheme()?Math.min(rad,dp(4)):rad;
            int[] sf=(fill!=null&&fill.length>=2)?fill:new int[]{0xB8FFFFFF,0x8CEAF4FF};
            int mid=sf[Math.min(1,sf.length-1)];
            // pale light-theme fills (alpha ~0x66) let the top
            // edge vanish into the backdrop; floor the alpha so
            // the track body is defined equally on every side.
            int a=Math.max(mid>>>24,pixelTheme()||cartoonTheme()||darkTheme()?0xCC:0xB3);
            int edgeC=alphaC(mid,a);
            int midC=alphaC(blendCol(mid,darkTheme()||pixelTheme()?0xFF000000:0xFFFFFFFF,0.10f),a);
            fp.setStyle(Paint.Style.FILL);
            fp.setShader(new LinearGradient(0,b.top,0,b.bottom,
                new int[]{edgeC,midC,edgeC},new float[]{0f,0.5f,1f},
                Shader.TileMode.CLAMP));
            RectF rf=new RectF(b.left+0.5f,b.top+0.5f,b.right-0.5f,b.bottom-0.5f);
            c.drawRoundRect(rf,r,r,fp);
            fp.setShader(null);fp.setAlpha(255);
            sp.setShader(null);sp.setStyle(Paint.Style.STROKE);
            sp.setStrokeWidth(Math.max(1f,dp(1)));
            sp.setColor(pixelTheme()?0xFF2F9E7E
                :cartoonTheme()?0xFF20242B
                :darkTheme()?0x66FFFFFF
                :alphaC(mixC(blendCol(accent(),clash(),0.5f),0xFF5A6472,0.55f),0x73));
            sp.setAlpha(255);
            float in=sp.getStrokeWidth()/2f;
            RectF of=new RectF(b.left+in,b.top+in,b.right-in,b.bottom-in);
            c.drawRoundRect(of,Math.max(0f,r-in),Math.max(0f,r-in),sp);
        }
        void drawFabSolid(Canvas c,Rect b){
            float opF=capsuleOpacityFor(CAP_FAB);
            int theme=0xFF000000|capColor(CAP_FAB);
            if(pixelTheme()||cartoonTheme()){
                // v17.39: no offset shadow slab behind ＋ either.
                RectF fr=new RectF(b.left+0.5f,b.top+0.5f,b.right-0.5f,b.bottom-0.5f);
                float frad=pixelTheme()?dp(4):fr.height()/2f; // v17.34 ＋ matches pixel UI square
                fp.setStyle(Paint.Style.FILL);
                fp.setShader(new LinearGradient(0,fr.top,0,fr.bottom,
                    new int[]{scaleAlpha(mixC(theme,0xFFFFFFFF,0.16f),opF),
                              scaleAlpha(theme,opF),
                              scaleAlpha(mixC(theme,0xFF000000,0.10f),opF)},
                    new float[]{0f,0.52f,1f},Shader.TileMode.CLAMP));
                if(pixelTheme())c.drawRoundRect(fr,frad,frad,fp);else c.drawOval(fr,fp);
                fp.setShader(null);
                sp.setShader(null);sp.setStyle(Paint.Style.STROKE);
                sp.setStrokeWidth(dp(pixelTheme()?1.6f:1.8f)); // v17.34 same outline as capsules
                sp.setColor(pixelTheme()?0xFF2F9E7E:0xFF20242B); // v17.41 ＋边框同其他胶囊青绿描边
                float inset=sp.getStrokeWidth()/2f;
                RectF of=new RectF(fr.left+inset,fr.top+inset,fr.right-inset,fr.bottom-inset);
                if(pixelTheme())c.drawRoundRect(of,frad,frad,sp);else c.drawOval(of,sp);
                return;
            }
            // v16.66: + button is a liquid-glass disc too (theme
            // tint kept vivid, white glyph on top, elevation oval
            // shadow unchanged, scroll fade is view alpha).
            if(android.os.Build.VERSION.SDK_INT>=33){
                float in0=dp(0.5f);
                RectF rf0=new RectF(b.left+in0,b.top+in0,b.right-in0,b.bottom-in0);
                boolean ok=false;
                try{ok=LiquidGlass.drawSurface(c,fp,rf0,rf0.height()/2f,
                    mixC(theme,0xFFFFFFFF,0.10f),theme,
                    mixC(theme,0xFF000000,0.12f),opF,false,false,1f,
                    tintC(0.93f),tintC(0.84f),accent(),clash(),dp(1));}
                catch(Throwable t){ok=false;}
                fp.setColor(0xFFFFFFFF);fp.setShader(null);
                if(ok)return;
            }
            // Original solid theme-colour disc (pre-v16.39 look)
            // at the full 60dp size, details fixed: everything
            // is drawOval + gradient (anti-aliased), so the arc
            // stays perfectly smooth with no facets, white
            // border or halo. The soft round shadow is the
            // view's elevation shadow cast from this drawable's
            // oval outline (see getOutline) - a true circular
            // shadow outside the bounds, never a rectangular
            // slab and never clipped straight inside the box.
            float in=dp(0.5f);
            RectF rf=rfTmp;
            rf.set(b.left+in,b.top+in,b.right-in,b.bottom-in);
            // Solid body: the original theme colour, with only
            // a gentle vertical depth (a touch lighter at the
            // top, a touch deeper at the bottom) so it reads
            // as a finished disc, not a flat sticker. Fully
            // opaque - no see-through, no milky white wash.
            Paint bodyP=fp;
            int topC=scaleAlpha(mixC(theme,0xFFFFFFFF,0.10f),opF);
            int midC=scaleAlpha(theme,opF);
            int botC=scaleAlpha(mixC(theme,0xFF000000,0.12f),opF);
            bodyP.setShader(new LinearGradient(0,rf.top,0,rf.bottom,
                new int[]{topC,midC,botC},new float[]{0f,0.52f,1f},
                Shader.TileMode.CLAMP));
            c.drawOval(rf,bodyP); bodyP.setShader(null);
            // Fine edge definition: a hairline in a deeper shade
            // of the theme colour, drawn just inside the arc -
            // crisp round edge, no white rim, no泛白.
            sp.setStrokeWidth(Math.max(1f,dp(1)*0.9f));
            sp.setShader(null);
            sp.setColor(scaleAlpha(
                alphaC(mixC(theme,0xFF000000,0.20f),0x59),opF));
            float sw=sp.getStrokeWidth()/2;
            RectF sf=new RectF(rf.left+sw,rf.top+sw,rf.right-sw,rf.bottom-sw);
            c.drawOval(sf,sp);
        }
        public void getOutline(Outline o){Rect b=getBounds();
            // v17.33: pixel outline must match the drawn 4dp square
            // corners - the old 23dp card outline cast a big-arc
            // shadow peeking past the dialog border (owner: 窗口边框没做好).
            float orad=pixelTheme()?Math.min(radius,dp(4)):radius;
            if(!pixelTheme()&&Math.abs(b.width()-b.height())<=2&&radius>=Math.min(b.width(),b.height())/2f-1.5f)o.setOval(b);
            else o.setRoundRect(b,(int)Math.min(orad,Math.min(b.width(),b.height())/2f));}
        public void setAlpha(int a){fp.setAlpha(a);}
        public void setColorFilter(ColorFilter cf){fp.setColorFilter(cf);}
        public int getOpacity(){return opaque?PixelFormat.OPAQUE:PixelFormat.TRANSLUCENT;}
    }
    // v13.1 全UI毛玻璃 fills: milky translucent (rainbow backdrop
    // tints through), opaque enough that dark text stays readable
    // and dialog text never ghosts over the dimmed page.
    // v15.9: fills are near-opaque (was 0x59-0x99 alpha). The
    // translucent fills were the motion-smear source: moving
    // cards let the previous frame show through. Same pale
    // tint colours, just no see-through.
    // v16.0: fill alphas restored to v8.8 dex values
    // (glass 0x66/0x80/0x8C/0x73, glassSoft 0x4D/0x66/0x73/0x59),
    // theme tint colours kept.
    GlassDrawable glass(float r){if(pixelTheme())return new GlassDrawable(r,
        new int[]{0xE61B2A52,0xE616213F,0xE6101A3A,0xE61B2A52},0x3339FF88);
        if(cartoonTheme())return new GlassDrawable(r,
        new int[]{0xF2FFFFFF,0xEDFFF8E7,0xE8FFE3EC,0xF2FFFFFF},0x1AFF4B4B);
        if(iosTheme())return new GlassDrawable(r,
        new int[]{0xE6FFFBF4,0xD9FFF3E2,0xCCE2F3F0,0xE6FFFBF4},0x1AFF7A45);
        if(darkTheme())return new GlassDrawable(r,
        new int[]{0xCC1C2333,0xD91A2130,0xE0171E2C,0xCC1C2333},0x332E4A7A);
        return new GlassDrawable(r,
        new int[]{0x66DCEBFF,alphaC(tintC(0.88f),0x80),alphaC(tintC(0.82f),0x8C),0x73EAF4FF},glowC());}
    GlassDrawable glassSoft(float r){if(pixelTheme())return new GlassDrawable(r,
        new int[]{0xD91B2A52,0xCC16213F,0xCC101A3A,0xD91B2A52},0x2639FF88);
        if(cartoonTheme())return new GlassDrawable(r,
        new int[]{0xE6FFF3D6,0xD9FFF1D6,0xD9DFF4FF,0xE6FFF3D6},0x14000000);
        if(iosTheme())return new GlassDrawable(r,
        new int[]{0xD9F7E8D4,0xCCF3E7D2,0xCCE0EFEA,0xD9F7E8D4},0x14000000); // 加州 sand track
        if(darkTheme())return new GlassDrawable(r,
        new int[]{0xCC232B3D,0xD9202738,0xE01C2333,0xCC232B3D},0x332E4A7A);
        return new GlassDrawable(r,
        new int[]{0x4DDCEBFF,alphaC(tintC(0.88f),0x66),alphaC(tintC(0.82f),0x73),0x59EAF4FF},
        alphaC(mixC(accent(),0xFFFFFFFF,0.45f),0x26));}
    // v15.2: dialog body fully OPAQUE (was ~86-90% alpha). The
    // translucent body let page text show through under dialog text
    // during the enter/exit zoom = the double-text ghosting in the
    // owner's 2026-12-26 video of 分类详情. Frosted look is kept by
    // the gradient + milk/grain/highlight overlays, not transparency.
    // v16.0: v8.8 glassDialog alphas 0xEA/0xF0/0xF2/0xED.
    GlassDrawable glassDialog(float r){return glassDialogInner(r);}
    GlassDrawable glassDialogInner(float r){if(pixelTheme())return new GlassDrawable(r,
        new int[]{0xF51B2A52,0xF216213F,0xF2101A3A,0xF51B2A52},0x3339FF88);
        if(cartoonTheme())return new GlassDrawable(r,
        new int[]{0xFAFFFFFF,0xF7FFF8E7,0xF2FFEAF2,0xFAFFFFFF},0x1AFF4B4B);
        if(iosTheme())return new GlassDrawable(r,
        new int[]{0xF2FFFBF4,0xEDFFF4E4,0xE8E6F4F1,0xF2FFFBF4},0x1AFF7A45);
        if(darkTheme())return new GlassDrawable(r,
        new int[]{0xF01B2233,0xF51A2130,0xF7171E2C,0xF01B2233},0x332E4A7A);
        return new GlassDrawable(r,
        new int[]{0xEAEFF8FF,alphaC(tintC(0.94f),0xF0),alphaC(tintC(0.90f),0xF2),0xEDF4FAFF},glowC());}
    // Near-opaque pill glass （备注/日期/时间/回到今天）: theme-tinted.
    GlassDrawable glassPillOpaque(float r){if(pixelTheme())return new GlassDrawable(r,
        new int[]{0xF21B2A52,0xED16213F,0xE6101A3A},0x3339FF88).asCapsule();
        if(cartoonTheme())return new GlassDrawable(r,
        new int[]{0xF7FFFFFF,0xF2FFF3D6,0xEDFFE3EC},0x1AFF4B4B).asCapsule();
        if(darkTheme())return new GlassDrawable(r,
        new int[]{0xE6232B3D,0xDE202738,0xD91C2333},0x332E4A7A).asCapsule();
        return new GlassDrawable(r,
        new int[]{0xE6FFFFFF,alphaC(tintC(0.92f),0xDE),alphaC(tintC(0.86f),0xD9)},glowC()).asCapsule();}
    GlassDrawable tabBarGlass(){return tabBarGlassInner();}
    GlassDrawable tabBarGlassInner(){if(pixelTheme())return new GlassDrawable(34,
        new int[]{0xE61B2A52,0xE616213F,0xE6101A3A,0xE61B2A52},0x3339FF88).asFlatShadow(); // v17.32 no slab: pill gaps truly equal
        if(cartoonTheme())return new GlassDrawable(34,
        new int[]{0xF2FFFFFF,0xEDFFF3D6,0xE8FFE3EC,0xF2FFFFFF},0x1AFF4B4B);
        if(iosTheme())return new GlassDrawable(34,
        new int[]{0xB8FFFBF4,0xA6FFF3E2,0xA6E2F3F0,0xB8FFFBF4},0x1AFF7A45); // 加州 translucent liquid tab bar
        if(darkTheme())return new GlassDrawable(34,
        new int[]{0xE61A2130,0xDE171E2C,0xD9141B28,0xE61A2130},0x332E4A7A);
        return new GlassDrawable(34,
        // v15.8: near-opaque bar - the old 0x73-0x99 fill let流水
        // text read through the tab bar while scrolling/jiggling.
        new int[]{alphaC(tintC(0.92f),0x99),alphaC(tintC(0.88f),0x8C),
                  alphaC(tintC(0.84f),0x80),alphaC(tintC(0.92f),0x99)},glowC());}
    GlassDrawable tabSearchGlass(boolean sel){int a=capColor(CAP_TAB);
        if(sel)return new GlassDrawable(40,new int[]{alphaC(mixC(a,0xFFFFFFFF,0.72f),0xE6),alphaC(mixC(a,0xFFFFFFFF,0.55f),0xD9),alphaC(mixC(a,0xFFFFFFFF,0.78f),0xE6)},alphaC(a,0x40));
        return tabBarGlass();}
    static int tabSlot(int idx){return idx;}
    static int slotTab(int slot){return slot;}
    // v13.6: all coloured capsules share ONE depth (owner: 胶囊蓝红绿
    // 颜色深浅统一,不被毛玻璃洗白). glassTint now renders exactly like
    // the deep-red delete capsule: opaque fill, minimal white sheen,
    // no milky磨砂 overlay - blue/red/green capsules match each other
    // and the segment pill instead of each path washing out differently.
    GlassDrawable glassTint(int color,float r){return glassTintDeep(color,r);}
    GlassDrawable glassTintDeep(int color,float r){
        int rgb=color&0x00FFFFFF;
        return new GlassDrawable(r,new int[]{0xFF000000|rgb,0xFF000000|rgb,0xFF000000|rgb},0x33000000|rgb).asDeepTint();}
    // v16.32: darken a theme colour (hue preserved) until white
    // text on it stays clearly readable - pale 撞色 (樱花粉/牙色/
    // 青柠) become deep rose/olive/slate instead of washing out.
    static int deepForWhiteText(int c){
        int x=0xFF000000|c;
        for(int i=0;i<8&&capLuminance(x)>0.30f;i++)
            x=mixC(x,0xFF000000,0.28f);
        return x;}
    // v16.32 (owner 2026-12-26): 彩蛋关闭胶囊渐变要明显 + 随
    // APP颜色 - obvious diagonal 主色 (lightened, then deepened
    // for white text) -> 撞色 (deepened, extra-dark end). With
    // no 撞色 theme (男生蓝/女生粉) it runs bright accent ->
    // deep accent, still a clearly visible gradient.
    GlassDrawable easterCloseGlass(float r){
        int start=deepForWhiteText(mixC(accent(),0xFFFFFFFF,0.12f));
        int end=clashAccent!=0
            ?mixC(deepForWhiteText(clash()),0xFF000000,0.12f)
            :mixC(start,0xFF000000,0.42f);
        int mid=blendCol(start,end,0.5f);
        return new GlassDrawable(r,new int[]{start,mid,end},
            0x33000000|(mid&0x00FFFFFF)).asStrongGrad();}
    // v14.4: capsule in its group's own colour + transparency.
    GlassDrawable capTint(int g,float r){return glassTintDeep(capColor(g),r).asCapGroup(g);}
    // v16.41: ＋按钮恢复原来那样 - solid theme-colour disc
    // (see drawFabSolid) with the original white ＋ glyph.
    GlassDrawable fabBackground(){return new GlassDrawable(60,
        new int[]{0xFF000000|capColor(CAP_FAB),
                  0xFF000000|capColor(CAP_FAB)},
        alphaC(capColor(CAP_FAB),0x33)).asFabSolid();}
    int fabPlusColor(){return pixelTheme()?0xFF101A3A:Color.WHITE;}
    // v14.5: group capsule keeping its default look until coloured -
    // light groups stay pale glass, the rest are solid tint.
    GlassDrawable capGlass(int g,float r){
        if(!capLightDefault(g))return capTint(g,r);
        if(pixelTheme())return new GlassDrawable(r,
            new int[]{0xF21B2A52,0xED16213F,0xE6101A3A},0x3339FF88).asCapGroup(g);
        if(cartoonTheme())return new GlassDrawable(r,
            g==CAP_INPUT?new int[]{0xF7FFFFFF,0xF2FFF8E7,0xEDFFEAF2}
                        :new int[]{0xF2FFF3D6,0xEDFFF1D6,0xE8DFF4FF},
            0x14000000).asCapGroup(g);
        if(iosTheme())return new GlassDrawable(r, // v17.27 加州 sand fill, warm translucent
            g==CAP_INPUT?new int[]{0xF2FFFBF4,0xEAFFF4E4,0xE6E6F4F1}
                        :new int[]{0xE0F7E8D4,0xD9F3E7D2,0xE0E0EFEA},
            0x14000000).asCapGroup(g);
        if(g==CAP_CANCEL||g==CAP_SYNC)
            return new GlassDrawable(r,darkTheme()
                ?new int[]{0xED232936,0xEA20262F,0xED232936}
                :new int[]{0xEDE3E3E6,0xEAE9E9EB,0xEDE9E9F2},
                0x1A000000).asCapGroup(g);
        if(g==CAP_INPUT)
            return new GlassDrawable(r,
                new int[]{0x99FFFFFF,alphaC(tintC(0.92f),0x8C),
                          alphaC(tintC(0.86f),0x80)},
                glowC()).asCapGroup(g);
        return new GlassDrawable(r,
            new int[]{0x66DCEBFF,alphaC(tintC(0.88f),0x80),
                      alphaC(tintC(0.82f),0x8C),0x73EAF4FF},
            glowC()).asCapGroup(g);}
    // 分类选中圆: each category's own colour until the group is tuned.
    GlassDrawable capGlassOr(int g,int fallback,float r){
        return capColorStored[g]!=0?capTint(g,r)
            :glassTintDeep(fallback,r).asCapGroup(g);}
    // 未选中圆 (category/account circles): soft glass until coloured.
    GlassDrawable capUnselCircle(){
        return capColorStored[CAP_UNSEL]!=0
            ?capTint(CAP_UNSEL,60).asSimple()
            :glassSoft(60).asSimple().asCapGroup(CAP_UNSEL);}
    // Dark summary card: deep desaturated shade of the accent hue
    // (boy navy / girl deep plum before, now any DIY hue).
    GlassDrawable glassDark(float r){
        if(pixelTheme())return new GlassDrawable(r,
            new int[]{0xFF14264D,0xFF0E1B38,0xFF081426},0x4039FF88);
        if(cartoonTheme())return new GlassDrawable(r,
            new int[]{0xFF35A6E8,0xFF2D9CDB,0xFF1E7FB8},0x40FFD93D);
        if(iosTheme())return new GlassDrawable(r, // v17.27 加州太平洋 summary glass
            new int[]{0xFF12A5B4,0xFF0E7C86,0xFF0A5E6E},0x40FF7A45);
        if(whiteTheme())return new GlassDrawable(r,
            new int[]{0xFFF0F0EC,0xFFEBEBE6,0xFFE4E4DE},0x10000000);
        if(darkTheme())return new GlassDrawable(r,
            new int[]{0xFF232E45,0xFF1B2438,0xFF141B2A},0x403A5A8C);
        if(clashAccent!=0)return new GlassDrawable(r,
            new int[]{alphaC(mixC(accent(),0xFF000000,0.30f),0xE0),
                      alphaC(mixC(accent(),0xFF000000,0.48f),0xD9),
                      alphaC(mixC(accent(),0xFF000000,0.62f),0xE6)},
            alphaC(mixC(clash(),0xFFFFFFFF,0.35f),0x40));
        return new GlassDrawable(r,
            new int[]{alphaC(hueC(0,0.45f,0.37f),0xE0),alphaC(hueC(0,0.52f,0.28f),0xD9),
                      alphaC(hueC(0,0.58f,0.20f),0xE6)},
            alphaC(mixC(accent(),0xFFFFFFFF,0.35f),0x40));}
    // v13.3: owner-supplied account icons - Alipay blue square with white
    // \u652f, WeChat green square with twin speech bubbles (watermarks cropped
    // out). Drawn from bundled PNGs, clipped circle or rounded-square so
    // every surface (assets / entry / query / lists) matches.
    static Bitmap bmpWechat,bmpAlipay;
    // v13.6: deepen brand colours (owner: 微信支付宝图标颜色加深,不要被
    // 毛玻璃洗白). Saturation lift + slight darken; white glyphs stay
    // near-white. Applied to the bitmap paint only, never a white overlay.
    static final ColorMatrixColorFilter BRAND_DEEPEN;
    static{
        ColorMatrix sat=new ColorMatrix(); sat.setSaturation(1.45f);
        ColorMatrix dark=new ColorMatrix(new float[]{
            0.92f,0,0,0,0, 0,0.92f,0,0,0, 0,0,0.92f,0,0, 0,0,0,1,0});
        dark.postConcat(sat);
        BRAND_DEEPEN=new ColorMatrixColorFilter(dark);
    }
    class BrandIconView extends View{
        final boolean wechat; final boolean roundIcon;
        // Separate paints: v13.5 reused one Paint and left its alpha at
        // 0x59 (the stroke colour) after the first draw, so every later
        // redraw washed the icon out to pale mint / pale blue - on the
        // assets page it looked like there was no icon at all.
        final Paint bmpP=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
        final Paint strokeP=new Paint(Paint.ANTI_ALIAS_FLAG);
        BrandIconView(boolean wechat){this(wechat,true);}
        BrandIconView(boolean wechat,boolean roundIcon){super(MainActivity.this);this.wechat=wechat;this.roundIcon=roundIcon;
            bmpP.setAlpha(255); bmpP.setColorFilter(BRAND_DEEPEN);
            strokeP.setStyle(Paint.Style.STROKE); strokeP.setColor(0x59FFFFFF);}
        protected void onDraw(Canvas c){
            float w=getWidth(),h=getHeight(),u=Math.min(w,h);
            float x=(w-u)/2,y=(h-u)/2,r=roundIcon?u*0.5f:u*0.24f;
            if(wechat&&bmpWechat==null)bmpWechat=BitmapFactory.decodeResource(getResources(),R.drawable.ic_wechat);
            if(!wechat&&bmpAlipay==null)bmpAlipay=BitmapFactory.decodeResource(getResources(),R.drawable.ic_alipay);
            Bitmap b=wechat?bmpWechat:bmpAlipay;
            Path clip=new Path();
            clip.addRoundRect(new RectF(x,y,x+u,y+u),r,r,Path.Direction.CW);
            c.save(); c.clipPath(clip);
            // opaque saturated base first so no frosted card shows through
            strokeP.setStyle(Paint.Style.FILL);
            strokeP.setColor(wechat?0xFF06B955:0xFF0F6FEB);
            c.drawRect(x,y,x+u,y+u,strokeP);
            if(b!=null){
                // slight zoom crops the source image's pale/black corners
                float z=u*0.045f;
                c.drawBitmap(b,null,new RectF(x-z,y-z,x+u+z,y+u+z),bmpP);
            }
            c.restore();
            // subtle white translucent stroke, consistent with frosted UI
            strokeP.setStyle(Paint.Style.STROKE); strokeP.setStrokeWidth(Math.max(1f,u*0.02f));
            strokeP.setColor(0x59FFFFFF);
            c.drawRoundRect(new RectF(x+strokeP.getStrokeWidth()/2,y+strokeP.getStrokeWidth()/2,x+u-strokeP.getStrokeWidth()/2,y+u-strokeP.getStrokeWidth()/2),r,r,strokeP);
        }
    }
    boolean isBrand(String icon){return "__wechat__".equals(icon)||"__alipay__".equals(icon);}
    String brandText(String icon){return isBrand(icon)?"¥":icon;}
    View iconView(String icon,float textSize){return iconView(icon,textSize,false);}
    // v16.97 简约线条图标 (owner sample): one Canvas line-icon set for
    // categories/income/accounts/tabs - flat stroke, recognisable at a
    // glance, colour per icon like the approved sample. Legacy emoji
    // stored in old account data map onto the same line icons.
    static String lineToken(String icon){
        if(icon==null)return null;
        if(icon.startsWith("__line_"))return icon;
        switch(icon){
            case "🍜":return "__line_food__"; case "🚌":return "__line_bus__";
            case "🛍️":case "🛍":return "__line_bag__"; case "🎮":return "__line_game__";
            case "📚":return "__line_book__"; case "💊":return "__line_pill__";
            case "📱":return "__line_phone__"; case "🧴":return "__line_bottle__";
            case "👥":return "__line_people__"; case "💼":return "__line_brief__";
            case "📦":return "__line_box__"; case "🧾":return "__line_list__";
            case "🏡":case "👛":return "__line_wallet__";
            case "💵":case "💸":return "__line_money__";
            case "🧑‍💻":return "__line_clock__"; case "📈":return "__line_chart__";
            case "🧧":return "__line_red__"; case "💰":return "__line_star__";
            case "💳":return "__line_card__"; case "🎓":return "__line_school__";
            default:return null;}}
    static int lineColor(String t){
        switch(t){
            case "__line_food__":return 0xFFF08A1D; case "__line_bus__":return 0xFF2E7DE0;
            case "__line_bag__":return 0xFFF24E93; case "__line_game__":return 0xFF8B5CF6;
            case "__line_book__":return 0xFF12A594; case "__line_pill__":return 0xFFE5484D;
            case "__line_phone__":return 0xFF2E7DE0; case "__line_bottle__":return 0xFF1CA65A;
            case "__line_people__":return 0xFF8B5CF6; case "__line_brief__":return 0xFFC2701E;
            case "__line_box__":return 0xFF0E9F8A; case "__line_list__":return darkTheme()?0xFFFFFFFF:0xFF5F6B7A; // v17.90 owner: 其他图标白色
            case "__line_wallet__":case "__line_dots__":return 0xFFF06A3A; // v17.91 owner: 其他账户三点 case "__line_money__":case "__line_salary__":return 0xFF1CA65A;
            case "__line_clock__":return 0xFF2E7DE0; case "__line_chart__":return 0xFF12A594;
            case "__line_red__":return 0xFFE53A2E; case "__line_star__":return 0xFFF5A623;
            case "__line_cash__":return 0xFF1CA65A; case "__line_card__":return 0xFF2E7DE0;
            case "__line_school__":return 0xFF6C5CE7;
            case "__line_calendar__":return 0xFFD95D54;
            case "__line_palette__":return 0xFFBF5AF2; case "__line_living__":return 0xFFF06A3A;
            case "__line_budget__":return 0xFFE5484D;
            default:return INK;}}
    class LineIconView extends View{
        final String token; int col;
        final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        LineIconView(String t){super(MainActivity.this);token=t;col=lineColor(t);
            p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeJoin(Paint.Join.ROUND);}
        void setLineColor(int c){col=c;invalidate();}
        float X(float f){return getWidth()*(0.5f+(f-0.5f)*0.78f);}
        float Y(float f){return getHeight()*(0.5f+(f-0.5f)*0.78f);}
        void ln(Canvas c,float x1,float y1,float x2,float y2){c.drawLine(X(x1),Y(y1),X(x2),Y(y2),p);}
        void rr(Canvas c,float x1,float y1,float x2,float y2,float r){
            c.drawRoundRect(new RectF(X(x1),Y(y1),X(x2),Y(y2)),r*getWidth(),r*getWidth(),p);}
        void ci(Canvas c,float x,float y,float r){c.drawCircle(X(x),Y(y),r*getWidth()*0.78f,p);}
        void dot(Canvas c,float x,float y){p.setStyle(Paint.Style.FILL);
            c.drawCircle(X(x),Y(y),getWidth()*0.040f,p);p.setStyle(Paint.Style.STROKE);}
        protected void onDraw(Canvas c){
            float u=Math.min(getWidth(),getHeight()); if(u<=0)return;
            p.setColor(col);p.setStrokeWidth(Math.max(1.5f,u*0.066f));
            switch(token){
            case "__line_food__":
                ln(c,0.62f,0.18f,0.86f,0.10f);ln(c,0.58f,0.30f,0.84f,0.24f);
                Path bowl=new Path();bowl.moveTo(X(0.14f),Y(0.42f));
                bowl.quadTo(X(0.18f),Y(0.82f),X(0.50f),Y(0.82f));
                bowl.quadTo(X(0.82f),Y(0.82f),X(0.86f),Y(0.42f));
                ln(c,0.12f,0.42f,0.88f,0.42f);c.drawPath(bowl,p);ln(c,0.38f,0.88f,0.62f,0.88f);c.drawArc(new RectF(X(0.28f),Y(0.10f),X(0.42f),Y(0.32f)),180,180,false,p);break;
            case "__line_bus__":
                rr(c,0.20f,0.14f,0.80f,0.78f,0.10f);ln(c,0.20f,0.48f,0.80f,0.48f);
                ln(c,0.50f,0.14f,0.50f,0.48f);dot(c,0.33f,0.66f);dot(c,0.67f,0.66f);
                ln(c,0.30f,0.78f,0.30f,0.88f);ln(c,0.70f,0.78f,0.70f,0.88f);ln(c,0.40f,0.66f,0.60f,0.66f);rr(c,0.40f,0.20f,0.60f,0.30f,0.03f);break;
            case "__line_bag__":
                // v17.80 owner: 购物图标再简化 - bag outline + handle only
                rr(c,0.24f,0.36f,0.76f,0.86f,0.06f);
                c.drawArc(new RectF(X(0.38f),Y(0.14f),X(0.62f),Y(0.46f)),180,180,false,p);break;
            case "__line_game__":
                rr(c,0.10f,0.32f,0.90f,0.72f,0.20f);
                ln(c,0.30f,0.44f,0.30f,0.60f);ln(c,0.22f,0.52f,0.38f,0.52f);
                dot(c,0.64f,0.44f);dot(c,0.76f,0.54f);dot(c,0.64f,0.62f);dot(c,0.52f,0.54f);break;
            case "__line_book__":
                ln(c,0.50f,0.24f,0.50f,0.80f);
                Path bk=new Path();bk.moveTo(X(0.50f),Y(0.24f));
                bk.quadTo(X(0.32f),Y(0.14f),X(0.16f),Y(0.20f));bk.lineTo(X(0.16f),Y(0.76f));
                bk.quadTo(X(0.32f),Y(0.70f),X(0.50f),Y(0.80f));
                bk.quadTo(X(0.68f),Y(0.70f),X(0.84f),Y(0.76f));bk.lineTo(X(0.84f),Y(0.20f));
                bk.quadTo(X(0.68f),Y(0.14f),X(0.50f),Y(0.24f));c.drawPath(bk,p);
                // v17.09 owner: 学习图标简约一点 - only open-book outline + spine, no inner lines
                break;
            case "__line_pill__":
                // v17.86 owner: 医疗保持💊药丸样子, 不用红十字
                c.save();c.rotate(45,getWidth()/2f,getHeight()/2f);
                rr(c,0.30f,0.14f,0.70f,0.86f,0.20f);ln(c,0.30f,0.50f,0.70f,0.50f);c.restore();ci(c,0.74f,0.74f,0.13f);ln(c,0.65f,0.83f,0.83f,0.65f);break;
            case "__line_phone__":
                // v17.88 owner: wifi arcs spaced apart, match preview - wider phone, clear wifi/home/top line
                p.setStrokeWidth(Math.max(1.8f,u*0.072f));
                rr(c,0.14f,0.08f,0.68f,0.94f,0.10f);
                ln(c,0.29f,0.22f,0.53f,0.22f);ci(c,0.41f,0.82f,0.065f);
                dot(c,0.71f,0.18f);
                p.setStrokeWidth(Math.max(1.6f,u*0.060f));
                c.drawArc(new RectF(X(0.60f),Y(0.07f),X(0.82f),Y(0.29f)),-62,74,false,p);
                c.drawArc(new RectF(X(0.47f),Y(-0.06f),X(0.95f),Y(0.42f)),-62,74,false,p);break;
            case "__line_bottle__":
                // v17.89 owner: 日用图标稍微放大, 与其他图标大小一致 (same pump bottle, scaled up)
                rr(c,0.27f,0.32f,0.73f,0.90f,0.10f);ln(c,0.50f,0.32f,0.50f,0.18f);
                ln(c,0.50f,0.18f,0.72f,0.18f);ln(c,0.72f,0.18f,0.72f,0.27f);
                ln(c,0.38f,0.32f,0.62f,0.32f);Path dr=new Path();dr.moveTo(X(0.50f),Y(0.50f));dr.quadTo(X(0.64f),Y(0.66f),X(0.57f),Y(0.75f));dr.quadTo(X(0.50f),Y(0.82f),X(0.43f),Y(0.75f));dr.quadTo(X(0.36f),Y(0.66f),X(0.50f),Y(0.50f));c.drawPath(dr,p);break;
            case "__line_people__":
                ci(c,0.38f,0.34f,0.16f);
                c.drawArc(new RectF(X(0.14f),Y(0.52f),X(0.62f),Y(0.96f)),180,180,false,p);
                ci(c,0.70f,0.40f,0.12f);
                c.drawArc(new RectF(X(0.54f),Y(0.56f),X(0.90f),Y(0.92f)),180,180,false,p);break;
            case "__line_brief__":
                rr(c,0.14f,0.34f,0.86f,0.82f,0.08f);
                c.drawArc(new RectF(X(0.36f),Y(0.16f),X(0.64f),Y(0.42f)),180,180,false,p);
                ln(c,0.14f,0.54f,0.86f,0.54f);rr(c,0.43f,0.47f,0.57f,0.63f,0.03f);dot(c,0.50f,0.55f);break;
            case "__line_box__":
                ln(c,0.50f,0.14f,0.86f,0.32f);ln(c,0.86f,0.32f,0.86f,0.70f);
                ln(c,0.86f,0.70f,0.50f,0.88f);ln(c,0.50f,0.88f,0.14f,0.70f);
                ln(c,0.14f,0.70f,0.14f,0.32f);ln(c,0.14f,0.32f,0.50f,0.14f);
                ln(c,0.14f,0.32f,0.50f,0.50f);ln(c,0.86f,0.32f,0.50f,0.50f);
                ln(c,0.50f,0.50f,0.50f,0.88f);ln(c,0.32f,0.23f,0.68f,0.41f);ln(c,0.62f,0.62f,0.74f,0.56f);break;
            case "__line_list__":
                // v17.04 owner: 其他图标去掉点，只横线
                rr(c,0.24f,0.12f,0.76f,0.88f,0.08f);
                ln(c,0.36f,0.34f,0.64f,0.34f);ln(c,0.36f,0.52f,0.64f,0.52f);ln(c,0.36f,0.70f,0.56f,0.70f);break;
            case "__line_tablist__":
                // v17.02 owner: 明细图标横线上的点去掉，只留清单线条
                rr(c,0.24f,0.12f,0.76f,0.88f,0.08f);
                ln(c,0.36f,0.34f,0.64f,0.34f);ln(c,0.36f,0.52f,0.64f,0.52f);ln(c,0.36f,0.70f,0.56f,0.70f);break;
            case "__line_budget__":
                // v17.97 owner: 本月预算图标外圈 + 中间一个红点
                ci(c,0.50f,0.50f,0.38f);
                p.setStyle(Paint.Style.FILL);
                c.drawCircle(X(0.50f),Y(0.50f),u*0.13f,p);
                p.setStyle(Paint.Style.STROKE);break;
            case "__line_dots__":
                // v17.93 owner: 其他账户圆形框内三点
                ci(c,0.50f,0.50f,0.40f);
                p.setStyle(Paint.Style.FILL);
                c.drawCircle(X(0.32f),Y(0.50f),u*0.060f,p);
                c.drawCircle(X(0.50f),Y(0.50f),u*0.060f,p);
                c.drawCircle(X(0.68f),Y(0.50f),u*0.060f,p);
                p.setStyle(Paint.Style.STROKE);break;
            case "__line_wallet__":case "__line_tabwallet__":
                rr(c,0.14f,0.30f,0.86f,0.78f,0.10f);
                ln(c,0.14f,0.30f,0.66f,0.16f);ln(c,0.66f,0.16f,0.78f,0.30f);
                ci(c,0.72f,0.54f,0.08f);dot(c,0.72f,0.54f);ln(c,0.24f,0.42f,0.56f,0.42f);break;
            case "__line_salary__":
                // v17.07 owner: 工资图标重做，工资卡+¥徽章，和现金钞票区分
                rr(c,0.10f,0.22f,0.86f,0.74f,0.09f);ln(c,0.10f,0.40f,0.86f,0.40f);
                ln(c,0.22f,0.58f,0.46f,0.58f);
                p.setStyle(Paint.Style.FILL);ci(c,0.72f,0.74f,0.17f);
                p.setColor(0xFFFFFFFF);p.setTextAlign(Paint.Align.CENTER);
                p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(u*0.26f);
                c.drawText("¥",X(0.72f),Y(0.835f),p);p.setColor(col);
                p.setStyle(Paint.Style.STROKE);p.setTextAlign(Paint.Align.LEFT);break;
            case "__line_money__":case "__line_cash__":
                // v17.04 owner: 现金图标里面改¥
                rr(c,0.10f,0.28f,0.90f,0.72f,0.06f);
                p.setStyle(Paint.Style.FILL);p.setTextAlign(Paint.Align.CENTER);
                p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(u*0.36f);
                c.drawText("¥",X(0.50f),Y(0.63f),p);
                p.setStyle(Paint.Style.STROKE);p.setTextAlign(Paint.Align.LEFT);break;
            case "__line_clock__":
                ci(c,0.50f,0.50f,0.38f);ln(c,0.50f,0.50f,0.50f,0.30f);
                ln(c,0.50f,0.50f,0.64f,0.58f);dot(c,0.50f,0.50f);ln(c,0.50f,0.16f,0.50f,0.22f);ln(c,0.50f,0.78f,0.50f,0.84f);ln(c,0.16f,0.50f,0.22f,0.50f);ln(c,0.78f,0.50f,0.84f,0.50f);break;
            case "__line_chart__":
                ln(c,0.18f,0.82f,0.18f,0.60f);ln(c,0.42f,0.82f,0.42f,0.44f);
                ln(c,0.66f,0.82f,0.66f,0.30f);
                ln(c,0.14f,0.42f,0.40f,0.28f);ln(c,0.40f,0.28f,0.56f,0.38f);
                ln(c,0.56f,0.38f,0.84f,0.16f);ln(c,0.70f,0.14f,0.84f,0.16f);
                ln(c,0.84f,0.16f,0.82f,0.30f);ln(c,0.12f,0.86f,0.88f,0.86f);break;
            case "__line_red__":
                // v17.00 owner: 红包里面不要横线，只留框+¥
                rr(c,0.26f,0.10f,0.74f,0.90f,0.08f);
                p.setStyle(Paint.Style.FILL);p.setTextAlign(Paint.Align.CENTER);
                p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(u*0.44f);
                c.drawText("¥",X(0.50f),Y(0.68f),p);
                p.setStyle(Paint.Style.STROKE);p.setTextAlign(Paint.Align.LEFT);break;
            case "__line_star__":
                Path st=new Path();
                for(int i=0;i<10;i++){double a=-Math.PI/2+i*Math.PI/5;
                    float r=i%2==0?0.40f:0.17f;
                    float px=0.5f+(float)(r*Math.cos(a)),py=0.5f+(float)(r*Math.sin(a));
                    if(i==0)st.moveTo(X(px),Y(py));else st.lineTo(X(px),Y(py));}
                st.close();c.drawPath(st,p);break; // v17.09 owner: 其他图标里面不要有点
            case "__line_card__":
                rr(c,0.10f,0.26f,0.90f,0.74f,0.08f);ln(c,0.10f,0.42f,0.90f,0.42f);
                rr(c,0.20f,0.54f,0.36f,0.66f,0.02f);ln(c,0.48f,0.60f,0.78f,0.60f);break;
            case "__line_school__":
                ln(c,0.18f,0.88f,0.18f,0.44f);ln(c,0.82f,0.88f,0.82f,0.44f);
                ln(c,0.10f,0.44f,0.50f,0.20f);ln(c,0.50f,0.20f,0.90f,0.44f);
                rr(c,0.42f,0.62f,0.58f,0.88f,0.02f);ci(c,0.50f,0.42f,0.07f);ln(c,0.50f,0.20f,0.50f,0.10f);ln(c,0.50f,0.10f,0.64f,0.14f);ln(c,0.64f,0.14f,0.50f,0.18f);dot(c,0.30f,0.62f);dot(c,0.70f,0.62f);break;
            case "__line_bars__":
                p.setStyle(Paint.Style.FILL);c.drawRoundRect(new RectF(X(0.16f),Y(0.56f),X(0.32f),Y(0.84f)),u*0.05f,u*0.05f,p);c.drawRoundRect(new RectF(X(0.42f),Y(0.38f),X(0.58f),Y(0.84f)),u*0.05f,u*0.05f,p);c.drawRoundRect(new RectF(X(0.68f),Y(0.18f),X(0.84f),Y(0.84f)),u*0.05f,u*0.05f,p);p.setStyle(Paint.Style.STROKE);ln(c,0.12f,0.88f,0.90f,0.88f);break;
            case "__line_pie__":
                ci(c,0.46f,0.54f,0.34f);ln(c,0.46f,0.54f,0.46f,0.20f);
                ln(c,0.46f,0.54f,0.76f,0.70f);
                Path sl=new Path();sl.moveTo(X(0.58f),Y(0.42f));
                sl.lineTo(X(0.58f),Y(0.14f));
                sl.arcTo(new RectF(X(0.24f),Y(0.08f),X(0.92f),Y(0.76f)),-90,80,false);
                sl.close();c.drawPath(sl,p);break;
            case "__line_calendar__":
                rr(c,0.16f,0.22f,0.84f,0.86f,0.08f);ln(c,0.16f,0.42f,0.84f,0.42f);
                ln(c,0.34f,0.12f,0.34f,0.30f);ln(c,0.66f,0.12f,0.66f,0.30f);
                dot(c,0.34f,0.58f);dot(c,0.50f,0.58f);dot(c,0.66f,0.58f);
                dot(c,0.34f,0.74f);dot(c,0.50f,0.74f);break;
            case "__line_palette__":
                // v17.80 简约线条调色盘
                ci(c,0.50f,0.50f,0.38f);dot(c,0.36f,0.36f);dot(c,0.58f,0.30f);dot(c,0.68f,0.48f);ci(c,0.40f,0.64f,0.09f);break;
            case "__line_living__":
                // v17.80 生活费=月历卡+¥，区别于其他账户钱包
                rr(c,0.16f,0.22f,0.84f,0.86f,0.08f);ln(c,0.16f,0.42f,0.84f,0.42f);
                ln(c,0.34f,0.12f,0.34f,0.30f);ln(c,0.66f,0.12f,0.66f,0.30f);
                p.setStyle(Paint.Style.FILL);p.setTextAlign(Paint.Align.CENTER);
                p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(u*0.30f);
                c.drawText("¥",X(0.50f),Y(0.75f),p);
                p.setStyle(Paint.Style.STROKE);p.setTextAlign(Paint.Align.LEFT);break;
            case "__line_search__":
                ci(c,0.44f,0.44f,0.30f);ln(c,0.66f,0.66f,0.88f,0.88f);break; // v17.49 owner: 放大镜简约线条 - circle + handle only
            default:ci(c,0.50f,0.50f,0.34f);break;
            }
        }
    }
    View iconView(String icon,float textSize,boolean square){
        if(isBrand(icon))return new BrandIconView("__wechat__".equals(icon),!square);
        String tok=lineToken(icon);
        if(tok!=null)return new LineIconView(tok);
        TextView t=tv(icon,textSize,INK,false);t.setGravity(Gravity.CENTER);return t;
    }
    // Backdrop: LIGHT pastel rainbow gradient (owner: not too dark) - sky blue
    // top-left, violet top-right, pink through the middle, orange
    // lower-right, yellow-green bottom-left. Plain gradient only - no
    // pattern, no ribbons, no animation, no scroll parallax. Anchored to
    // the full physical screen size, so opening the keyboard / typing in
    // search (which resizes the window) does not rescale or shift it.

    // v17.29 theme backdrop ornaments. Aurora is cached once, so
    // these detailed sprites/stickers cost nothing while scrolling.
    void drawPixelSprite(Canvas c,Paint p,String[] rows,float x,float y,float cell,int color){
        p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor(color);
        for(int r=0;r<rows.length;r++)
            for(int col=0;col<rows[r].length();col++)
                if(rows[r].charAt(col)!='.')
                    c.drawRect(x+col*cell,y+r*cell,x+(col+1)*cell+0.5f,y+(r+1)*cell+0.5f,p);
    }
    void drawPixelHeart(Canvas c,Paint p,float x,float y,float cell,int color){
        drawPixelSprite(c,p,new String[]{".XX.XX.","XXXXXXX","XXXXXXX",".XXXXX.","..XXX..","...X..."},x,y,cell,color);
    }
    void drawPixelCoin(Canvas c,Paint p,float x,float y,float cell){
        p.setShader(null);p.setStyle(Paint.Style.FILL);
        p.setColor(0xFFFFD93D);
        c.drawRect(x+cell,y,x+5*cell,y+6*cell,p);
        c.drawRect(x,y+cell,x+6*cell,y+5*cell,p);
        p.setColor(0xFFFFF3A6);c.drawRect(x+cell,y+cell,x+5*cell,y+5*cell,p);
        p.setColor(0xFFB8860B);c.drawRect(x+2.6f*cell,y+1.4f*cell,x+3.4f*cell,y+4.6f*cell,p);
        c.drawRect(x+1.8f*cell,y+2.2f*cell,x+4.2f*cell,y+2.9f*cell,p);
        c.drawRect(x+1.8f*cell,y+3.3f*cell,x+4.2f*cell,y+4.0f*cell,p);
    }
    void drawCartoonStar(Canvas c,Paint p,float cx,float cy,float r,int color){
        Path path=new Path();
        for(int i=0;i<10;i++){
            double a=-Math.PI/2+i*Math.PI/5;
            float rr=i%2==0?r:r*0.46f;
            float x=cx+(float)(rr*Math.cos(a)),y=cy+(float)(rr*Math.sin(a));
            if(i==0)path.moveTo(x,y);else path.lineTo(x,y);
        }
        path.close();
        p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor(color);c.drawPath(path,p);
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2));p.setColor(0xFF20242B);c.drawPath(path,p);
        p.setStyle(Paint.Style.FILL);
    }
    void drawCartoonHeart(Canvas c,Paint p,float cx,float cy,float r,int color){
        Path path=new Path();
        path.moveTo(cx,cy+r*0.85f);
        path.cubicTo(cx-r*1.25f,cy+r*0.05f,cx-r*0.72f,cy-r*0.95f,cx,cy-r*0.28f);
        path.cubicTo(cx+r*0.72f,cy-r*0.95f,cx+r*1.25f,cy+r*0.05f,cx,cy+r*0.85f);
        path.close();
        p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor(color);c.drawPath(path,p);
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2));p.setColor(0xFF20242B);c.drawPath(path,p);
        p.setStyle(Paint.Style.FILL);
    }
    void drawCartoonCloud(Canvas c,Paint p,float x,float y,float s){
        p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor(0xFFFFFFFF);
        c.drawCircle(x,y,dp(22)*s,p);c.drawCircle(x+dp(28)*s,y-dp(8)*s,dp(28)*s,p);
        c.drawCircle(x+dp(58)*s,y,dp(22)*s,p);
        c.drawRect(x-dp(20)*s,y,x+dp(78)*s,y+dp(20)*s,p);
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2.5f));p.setColor(0xFF20242B);
        c.drawArc(new RectF(x-dp(22)*s,y-dp(22)*s,x+dp(22)*s,y+dp(22)*s),90,180,false,p);
        c.drawArc(new RectF(x+dp(0)*s,y-dp(36)*s,x+dp(56)*s,y+dp(20)*s),180,180,false,p);
        c.drawArc(new RectF(x+dp(36)*s,y-dp(22)*s,x+dp(80)*s,y+dp(22)*s),270,180,false,p);
        c.drawLine(x-dp(20)*s,y+dp(20)*s,x+dp(78)*s,y+dp(20)*s,p);
        p.setStyle(Paint.Style.FILL);
    }
    void drawAurora(Canvas c,float w,float h,float ox,float oy){
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        float scrW=getResources().getDisplayMetrics().widthPixels;
        float scrH=getResources().getDisplayMetrics().heightPixels;
        if(scrW<=0)scrW=w; if(scrH<=0)scrH=h;
        // base diagonal. 撞色主题: 主色 pale -> near-white -> 撞色
        // pale, so the backdrop itself carries the colour tension;
        // 男生/女生 presets keep the rainbow aurora.

        if(pixelTheme()){
            // Deep arcade navy, neon grid, pixel HUD ornaments and a
            // brick floor. Elements hug the edges so cards stay legible.
            p.setShader(new LinearGradient(ox,oy,ox+scrW*0.25f,oy+scrH,
                new int[]{0xFF101A3A,0xFF0B1530,0xFF07101F,0xFF0B2A3A},
                new float[]{0f,0.38f,0.74f,1f},Shader.TileMode.CLAMP));
            c.drawRect(ox,oy,ox+w,oy+h,p);p.setShader(null);
            p.setAntiAlias(false);
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1f,dp(1)*0.7f));
            p.setColor(0x1839D5FF);
            for(float x=ox;x<=ox+w;x+=dp(24))c.drawLine(x,oy,x,oy+h,p);
            for(float y=oy;y<=oy+h;y+=dp(24))c.drawLine(ox,y,ox+w,y,p);
            p.setStyle(Paint.Style.FILL);
            int[] starCols={0xFFFFFFFF,0xFFFFD93D,0xFF39D5FF,0xFFFF7AC8};
            for(int i=0;i<90;i++){
                float x=ox+scrW*(((i*67)%100)/100f);
                float y=oy+scrH*(((i*41+17)%100)/100f);
                float cell=dp(i%7==0?4:2.5f);
                p.setColor(starCols[i%starCols.length]);
                c.drawRect(x,y,x+cell,y+cell,p);
                if(i%11==0){c.drawRect(x-cell,y+cell*0.35f,x+cell*2,y+cell*0.65f,p);
                    c.drawRect(x+cell*0.35f,y-cell,x+cell*0.65f,y+cell*2,p);}
            }
            // HUD hearts + coin, upper-right / left edge.
            drawPixelHeart(c,p,ox+scrW*0.79f,oy+scrH*0.055f,dp(3.2f),0xFFFF4D6D);
            drawPixelHeart(c,p,ox+scrW*0.875f,oy+scrH*0.055f,dp(3.2f),0xFFFF4D6D);
            drawPixelHeart(c,p,ox+scrW*0.96f,oy+scrH*0.055f,dp(3.2f),0xFF33415E);
            drawPixelCoin(c,p,ox+dp(8),oy+scrH*0.34f,dp(4));
            drawPixelCoin(c,p,ox+scrW-dp(42),oy+scrH*0.48f,dp(5));
            // ? block.
            float qx=ox+scrW-dp(62),qy=oy+scrH*0.22f,qs=dp(46);
            p.setColor(0xFFFF9F1C);c.drawRect(qx,qy,qx+qs,qy+qs,p);
            p.setColor(0xFFFFC65C);c.drawRect(qx+dp(5),qy+dp(5),qx+qs-dp(5),qy+qs-dp(5),p);
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(3));p.setColor(0xFF07101F);
            c.drawRect(qx+dp(1.5f),qy+dp(1.5f),qx+qs-dp(1.5f),qy+qs-dp(1.5f),p);
            p.setStyle(Paint.Style.FILL);p.setColor(0xFF07101F);
            float riv=dp(4);
            c.drawRect(qx+dp(5),qy+dp(5),qx+dp(5)+riv,qy+dp(5)+riv,p);
            c.drawRect(qx+qs-dp(9),qy+dp(5),qx+qs-dp(5),qy+dp(9),p);
            c.drawRect(qx+dp(5),qy+qs-dp(9),qx+dp(9),qy+qs-dp(5),p);
            c.drawRect(qx+qs-dp(9),qy+qs-dp(9),qx+qs-dp(5),qy+qs-dp(5),p);
            p.setAntiAlias(true);p.setTypeface(Typeface.create(Typeface.MONOSPACE,Typeface.BOLD));
            p.setTextAlign(Paint.Align.CENTER);p.setTextSize(dp(30));p.setColor(0xFFFFFFFF);
            c.drawText("?",qx+qs/2f,qy+qs*0.74f,p);
            p.setTextAlign(Paint.Align.LEFT);p.setTypeface(Typeface.DEFAULT);p.setAntiAlias(false);
            // Pixel hero, lower-left above the tab bar.
            float hx=ox+dp(10),hy=oy+scrH*0.70f,cell=dp(5);
            drawPixelSprite(c,p,new String[]{"..XXXXXX..",".XXXXXXXX.","XXSSSSSSXX",".SESSSSES.",".SSSSSSSS.","..SSSSSS.."},
                hx,hy,cell,0xFFFF4B4B);
            drawPixelSprite(c,p,new String[]{"...SSSS...","..SSSSSS..",".SSSSSSSS.",".SSSSSSSS."},
                hx,hy+cell*4,cell,0xFFFFC79A);
            p.setColor(0xFF20242B);
            c.drawRect(hx+cell*3,hy+cell*6.4f,hx+cell*3.8f,hy+cell*7.3f,p);
            c.drawRect(hx+cell*6.2f,hy+cell*6.4f,hx+cell*7,hy+cell*7.3f,p);
            drawPixelSprite(c,p,new String[]{"..RRRRRR..",".RRBBBBRR.","RRBBBBBBRR",".BBBBBBBB.",".BBB..BBB.",".BBB..BBB."},
                hx,hy+cell*8,cell,0xFF2D9CDB);
            p.setColor(0xFFFF4B4B);
            c.drawRect(hx+cell*2,hy+cell*8,hx+cell*4,hy+cell*11,p);
            c.drawRect(hx+cell*6,hy+cell*8,hx+cell*8,hy+cell*11,p);
            p.setColor(0xFFFFD93D);
            c.drawRect(hx+cell*3.4f,hy+cell*9.4f,hx+cell*4.2f,hy+cell*10.2f,p);
            c.drawRect(hx+cell*5.8f,hy+cell*9.4f,hx+cell*6.6f,hy+cell*10.2f,p);
            p.setColor(0xFF6B3410);
            c.drawRect(hx+cell,hy+cell*14,hx+cell*4.4f,hy+cell*15.2f,p);
            c.drawRect(hx+cell*5.6f,hy+cell*14,hx+cell*9,hy+cell*15.2f,p);
            // Brick floor along the bottom edge.
            float floorY=oy+scrH-dp(58),bh=dp(18),bw=dp(54);
            for(int row=0;row<4;row++){
                float y=floorY+row*bh;
                for(float x=ox-bw+(row%2)*bw/2f;x<ox+w;x+=bw){
                    p.setColor(row%2==0?0xFF8A4B24:0xFF74401F);
                    c.drawRect(x+dp(1),y+dp(1),x+bw-dp(1),y+bh-dp(1),p);
                    p.setColor(0xFFB96A32);
                    c.drawRect(x+dp(3),y+dp(3),x+bw-dp(3),y+dp(6),p);
                }
            }
            p.setAntiAlias(true);p.setStyle(Paint.Style.FILL);p.setShader(null);
            return;
        }
        if(cartoonTheme()){
            // Cream sky, rainbow, outlined clouds and
            // sticker stars/hearts around the edges.
            p.setShader(new LinearGradient(ox,oy,ox+scrW*0.3f,oy+scrH,
                new int[]{0xFFDFF4FF,0xFFFFF7DC,0xFFFFE3EE,0xFFE4F7E8},
                new float[]{0f,0.38f,0.72f,1f},Shader.TileMode.CLAMP));
            c.drawRect(ox,oy,ox+w,oy+h,p);p.setShader(null);
            p.setStyle(Paint.Style.FILL);
            for(int i=0;i<70;i++){
                float x=ox+scrW*(((i*53)%100)/100f);
                float y=oy+scrH*(((i*37+11)%100)/100f);
                p.setColor(i%3==0?0x33FF8FAB:(i%3==1?0x332D9CDB:0x33FFD93D));
                c.drawCircle(x,y,dp(i%5==0?5:3),p);
            }
            // Rainbow, upper-right.
            float rx=ox+scrW*0.98f,ry=oy+scrH*0.20f;
            int[] rainbow={0xFFFF4B4B,0xFFFF9F1C,0xFFFFD93D,0xFF22B573,0xFF2D9CDB,0xFF9B5DE5};
            p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
            for(int i=0;i<rainbow.length;i++){
                p.setColor(rainbow[i]);p.setStrokeWidth(dp(13));
                float rr=scrW*(0.46f-i*0.035f);
                c.drawArc(new RectF(rx-rr,ry-rr,rx+rr,ry+rr),180,180,false,p);
            }
            p.setStrokeCap(Paint.Cap.BUTT);
            // v17.36 (owner): cartoon smiling sun removed.
            drawCartoonCloud(c,p,ox+dp(8),oy+scrH*0.30f,0.82f);
            drawCartoonCloud(c,p,ox+scrW-dp(92),oy+scrH*0.42f,0.72f);
            drawCartoonCloud(c,p,ox+dp(18),oy+scrH*0.78f,0.66f);
            drawCartoonStar(c,p,ox+scrW*0.90f,oy+scrH*0.62f,dp(22),0xFFFFD93D);
            drawCartoonStar(c,p,ox+scrW*0.08f,oy+scrH*0.56f,dp(17),0xFF7BD3F7);
            drawCartoonHeart(c,p,ox+scrW*0.92f,oy+scrH*0.78f,dp(20),0xFFFF6B9D);
            drawCartoonHeart(c,p,ox+scrW*0.10f,oy+scrH*0.90f,dp(16),0xFFFF4B4B);
            // Speech-bubble sticker, right edge.
            float bx=ox+scrW-dp(112),by=oy+scrH*0.27f;
            p.setStyle(Paint.Style.FILL);p.setColor(0xFFFFFFFF);
            RectF bubble=new RectF(bx,by,bx+dp(96),by+dp(48));
            c.drawRoundRect(bubble,dp(22),dp(22),p);
            Path tail=new Path();tail.moveTo(bx+dp(24),by+dp(44));
            tail.lineTo(bx+dp(10),by+dp(64));tail.lineTo(bx+dp(44),by+dp(46));tail.close();
            c.drawPath(tail,p);
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(3));p.setColor(0xFF20242B);
            c.drawRoundRect(bubble,dp(22),dp(22),p);
            c.drawLine(bx+dp(24),by+dp(45),bx+dp(10),by+dp(64),p);
            c.drawLine(bx+dp(10),by+dp(64),bx+dp(44),by+dp(46),p);
            p.setStyle(Paint.Style.FILL);p.setTypeface(Typeface.DEFAULT_BOLD);
            p.setTextAlign(Paint.Align.CENTER);p.setTextSize(dp(19));p.setColor(0xFF20242B);
            c.drawText("记一笔!",bx+dp(48),by+dp(31),p);
            p.setTextAlign(Paint.Align.LEFT);p.setTypeface(Typeface.DEFAULT);
            p.setStyle(Paint.Style.FILL);p.setShader(null);
            return;
        }
        if(darkTheme()){
            p.setShader(new LinearGradient(ox,oy,ox,oy+scrH,
                new int[]{0xFF10141F,0xFF0E121C,0xFF0B0E15,0xFF090C12},
                new float[]{0f,0.4f,0.75f,1f},Shader.TileMode.CLAMP));
            c.drawRect(ox,oy,ox+w,oy+h,p);
            p.setShader(new RadialGradient(ox+scrW*0.85f,oy+scrH*0.08f,scrW*0.9f,
                new int[]{0x263A5A8C,0x003A5A8C},new float[]{0f,1f},Shader.TileMode.CLAMP));
            c.drawRect(ox,oy,ox+w,oy+h,p); p.setShader(null); return;
        }
        if(iosTheme()){
            // v17.27 加州风格: sunset sky over sand into Pacific teal,
            // soft 落日橙/珊瑚/金黄/棕榈绿/太平洋青 glows under
            // translucent liquid glass.
            // v17.27 dreamy California: lavender-pink sunset sky melting
            // into peach sand and mint Pacific, glowing sun halo, soft
            // horizon bands and tiny sparkles under translucent glass.
            p.setShader(new LinearGradient(ox,oy,ox+scrW*0.35f,oy+scrH,
                new int[]{0xFFE3C6F5,0xFFFFC7E3,0xFFFFB59E,0xFFFFE0B8,0xFFCDEFEA,0xFFA8DFF0},
                new float[]{0f,0.22f,0.45f,0.62f,0.84f,1f},Shader.TileMode.CLAMP));
            c.drawRect(ox,oy,ox+w,oy+h,p);
            float[][] ig={{0.05f,0.03f,0.95f},{0.95f,0.10f,0.95f},
                          {0.50f,0.42f,1.05f},{0.98f,0.72f,0.95f},{0.02f,0.96f,0.95f},{0.45f,0.88f,0.85f}};
            int[] ic={0x66B388FF,0x66FF7A9E,0x59FF9E64,0x4DFFC24B,0x5912C2B4,0x407AD1F5};
            for(int i=0;i<ig.length;i++){
                p.setShader(new RadialGradient(ox+scrW*ig[i][0],oy+scrH*ig[i][1],scrW*ig[i][2],
                    new int[]{ic[i],ic[i]&0x00FFFFFF},new float[]{0f,1f},Shader.TileMode.CLAMP));
                c.drawRect(ox,oy,ox+w,oy+h,p);}
            // setting sun + halo rings, upper right
            float sunX=ox+scrW*0.82f,sunY=oy+scrH*0.16f;
            p.setShader(new RadialGradient(sunX,sunY,scrW*0.55f,
                new int[]{0x8CFFF3C4,0x40FFB37A,0x00FFB37A},new float[]{0f,0.35f,1f},Shader.TileMode.CLAMP));
            c.drawCircle(sunX,sunY,scrW*0.55f,p);
            p.setShader(null);p.setStyle(Paint.Style.STROKE);
            for(int i=0;i<3;i++){p.setColor(0x2EFFFFFF);p.setStrokeWidth(dp(10-i*2));
                c.drawCircle(sunX,sunY,scrW*(0.16f+i*0.09f),p);}
            p.setStyle(Paint.Style.FILL);p.setColor(0xCCFFF8DC);
            c.drawCircle(sunX,sunY,scrW*0.105f,p);
            // dreamy horizon glow bands
            for(int i=0;i<3;i++){
                float by=oy+scrH*(0.58f+i*0.13f);
                p.setShader(new LinearGradient(ox,by-dp(46),ox,by+dp(46),
                    new int[]{0x00FFFFFF,i==0?0x40FFB3C7:(i==1?0x38FFD9A0:0x389FE8DD),0x00FFFFFF},
                    new float[]{0f,0.5f,1f},Shader.TileMode.CLAMP));
                c.drawRect(ox,by-dp(46),ox+w,by+dp(46),p);}
            // tiny deterministic sparkles
            p.setShader(null);
            for(int i=0;i<70;i++){
                float fx=((i*73)%100)/100f, fy=((i*37+13)%100)/100f;
                float r=dp(1)+((i*7)%3)*dp(0.7f);
                p.setColor(i%3==0?0x66FFFFFF:0x40FFF3C4);
                c.drawCircle(ox+scrW*fx,oy+scrH*fy,r,p);
                if(i%9==0){p.setStrokeWidth(dp(1));p.setStyle(Paint.Style.STROKE);
                    float sx=ox+scrW*fx,sy=oy+scrH*fy,arm=dp(5);
                    c.drawLine(sx-arm,sy,sx+arm,sy,p);c.drawLine(sx,sy-arm,sx,sy+arm,p);
                    p.setStyle(Paint.Style.FILL);}}
            // v17.27 reference: purple-pink-orange sunset, palm
            // silhouettes and sea shimmer at the bottom.
            float seaY=oy+scrH*0.80f;
            p.setShader(new LinearGradient(ox,seaY,ox,oy+scrH,
                new int[]{0x66FF9E7A,0x59C86DD7,0x6612A5B4},new float[]{0f,0.45f,1f},Shader.TileMode.CLAMP));
            c.drawRect(ox,seaY,ox+w,oy+scrH,p);p.setShader(null);
            p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
            for(int i=0;i<26;i++){
                float yy=seaY+dp(8)+i*(scrH*0.20f/26f);
                float xx=ox+scrW*(((i*41)%70)/100f+0.05f);
                float len=dp(18)+((i*13)%5)*dp(14);
                p.setColor(i%3==0?0x59FFFFFF:(i%3==1?0x4DFFD9A0:0x409FE8DD));
                p.setStrokeWidth(dp(2));
                c.drawLine(xx,yy,Math.min(ox+w,xx+len),yy,p);}
            // palm silhouettes (trunk curve + fronds), translucent plum
            float[][] palms={{0.06f,1.02f,0.34f,1f},{0.94f,1.02f,0.40f,-1f},{0.86f,1.02f,0.26f,-1f}};
            for(float[] pm:palms){
                float bx=ox+scrW*pm[0],by=oy+scrH*pm[1],ph=scrH*pm[2],dir=pm[3];
                float tx=bx+dir*scrW*0.07f,ty=by-ph;
                p.setColor(0x4D4A2A5E);p.setStrokeWidth(dp(7));
                Path trunk=new Path();trunk.moveTo(bx,by);
                trunk.quadTo(bx+dir*scrW*0.01f,by-ph*0.55f,tx,ty);
                c.drawPath(trunk,p);
                p.setStrokeWidth(dp(4));
                for(int f=0;f<7;f++){
                    float ang=(float)Math.toRadians(-165+f*28);
                    float ex=tx+(float)Math.cos(ang)*scrW*0.13f;
                    float ey=ty+(float)Math.sin(ang)*scrH*0.055f+dp(18);
                    Path fr=new Path();fr.moveTo(tx,ty);
                    fr.quadTo(tx+(ex-tx)*0.55f,ty-dp(26),ex,ey);
                    c.drawPath(fr,p);}}
            p.setStyle(Paint.Style.FILL);
            p.setShader(null); return;
        }
        if(whiteTheme()){
            p.setShader(new LinearGradient(ox,oy,ox,oy+scrH,
                new int[]{0xFFF4F4F1,0xFFF1F1EE,0xFFECECE8,0xFFE8E8E3},
                new float[]{0f,0.4f,0.75f,1f},Shader.TileMode.CLAMP));
            c.drawRect(ox,oy,ox+w,oy+h,p); p.setShader(null); return;
        }
        if(clashAccent!=0){
            p.setShader(new LinearGradient(ox,oy,ox+scrW*0.35f,oy+scrH,
                new int[]{mixC(accent(),0xFFFFFFFF,0.88f),mixC(accent(),0xFFFFFFFF,0.95f),
                          0xFFFCFCFE,mixC(clash(),0xFFFFFFFF,0.93f),
                          mixC(clash(),0xFFFFFFFF,0.86f)},
                new float[]{0f,0.28f,0.52f,0.78f,1f},Shader.TileMode.CLAMP));
        }else{
            p.setShader(new LinearGradient(ox,oy,ox+scrW*0.35f,oy+scrH,
                new int[]{hueC(-8,0.06f,1f),hueC(35,0.10f,1f),hueC(90,0.14f,1f),
                          hueC(150,0.10f,1f),hueC(195,0.12f,0.99f),hueC(235,0.09f,0.98f)},
                new float[]{0f,0.20f,0.42f,0.62f,0.82f,1f},Shader.TileMode.CLAMP));
        }
        c.drawRect(ox,oy,ox+w,oy+h,p);
        // soft colour glows placing each hue where the reference has it
        float[][] glows={
            // cx, cy, radius(frac of scrW)
            {0.02f,0.02f,0.85f},   // sky blue, top-left
            {0.98f,0.06f,0.90f},   // violet, top-right
            {0.55f,0.46f,0.95f},   // pink, middle
            {0.98f,0.72f,0.90f},   // orange, lower-right
            {0.04f,0.96f,0.90f},   // yellow-green, bottom-left
        };
        int[] glowCols=clashAccent!=0
            ?new int[]{alphaC(mixC(accent(),0xFFFFFFFF,0.35f),0x4D),
                alphaC(mixC(clash(),0xFFFFFFFF,0.30f),0x4D),
                alphaC(mixC(accent(),0xFFFFFFFF,0.55f),0x33),
                alphaC(mixC(clash(),0xFFFFFFFF,0.40f),0x40),
                alphaC(mixC(accent(),0xFFFFFFFF,0.45f),0x40)}
            :new int[]{alphaC(hueC(-10,0.28f,1f),0x40),alphaC(hueC(40,0.30f,1f),0x40),
                alphaC(hueC(95,0.25f,1f),0x33),alphaC(hueC(155,0.28f,1f),0x40),
                alphaC(hueC(215,0.25f,1f),0x40)};
        for(int i=0;i<glows.length;i++){
            float[] g=glows[i];
            int col=glowCols[i];
            p.setShader(new RadialGradient(ox+scrW*g[0],oy+scrH*g[1],scrW*g[2],
                new int[]{col,col&0x00FFFFFF},new float[]{0f,1f},Shader.TileMode.CLAMP));
            c.drawRect(ox,oy,ox+w,oy+h,p);
        }
        p.setShader(null);
        p.setStyle(Paint.Style.FILL);
    }
    class AuroraView extends View{
        android.graphics.Bitmap cache=null; int cw=0,ch=0;
        AuroraView(){super(MainActivity.this);}
        protected void onDraw(Canvas c){
            int w=getWidth(),h=getHeight(); if(w<=0||h<=0)return;
            // Perf (v10.6): the backdrop is static, so render its six
            // full-screen gradients once into a bitmap; every later
            // frame (scroll, dialog fade, page switch) is one blit
            // instead of ~6x full-screen gradient overdraw.
            if(cache==null||cw!=w||ch!=h){
                if(cache!=null)cache.recycle();
                cache=android.graphics.Bitmap.createBitmap(w,h,android.graphics.Bitmap.Config.ARGB_8888);
                drawAurora(new Canvas(cache),w,h,0,0); cw=w; ch=h;
            }
            c.drawBitmap(cache,0,0,null);
        }
    }


    // v17.23 owner: 不要颜色晕染, 不要光线反射 - enlarged capsule
    // is plain transparent glass (soft dark silhouette only).

    // Liquid tab pill: samples the backdrop scene aligned to its screen
    // position and magnifies it (lens), so the silk folds bend inside the
    // pill while it slides - the open-source backdrop+lens recipe in miniature.
    // v17.83 continuous-curvature capsule: superellipse outline,
    // top/bottom bow out slightly, sides round, no ellipse point.
    // v17.84 visible bow: top/bottom edges arc out by bow px at
    // centre (7dp at full lift), sides are semicircles radius
    // b-bow. Explicit outline - superellipse n=3.5 was near-flat.

    // v17.78 frame study: capsule height = bar height (no over-height),
    // width ~1.25 cell, true stadium radius h/2, no bow.
    class LiquidPillView extends View{
        float lift=0f; float velN=0f; // v17.10 velocity -1..1 shifts refraction/highlight
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        // Cached shaders (owner: 丝滑流畅不掉帧): the slide invalidates
        // every frame, so onDraw must not allocate gradients or query
        // window locations per frame - rebuild only when size changes.
        Shader bodySh,tintSh,rimSh,hiSh; float shW=0,shH=0; int shAccent=0; float shTrans=-1f;
        LiquidPillView(){super(MainActivity.this);}
        protected void onDraw(Canvas c){
            float w=getWidth(),h=getHeight(); if(w<=0)return;
            float rad=pixelTheme()?dp(3):h/2f; // v17.40 pixel pill arc matches square bar (was dp9 in dp4 bar = loose)
            RectF rf=pixelTheme()?new RectF(0,0,w,h):new RectF(1,1,w-1,h-1);
            // v17.78 owner: enlarged capsule top/bottom were flat
            // straight edges (round-rect radius h/2 leaves a straight
            // run). Morph radii toward a full ellipse as lift rises:
            // radX h/2 -> w/2, so top/bottom bow out in one complete
            // arc with no flat cut, at rest unchanged capsule.
            // v17.82 video shape: wide stadium, top/bottom bow out in one arc
            float radX=rad, radY=rad; // v17.77 restored capsule radii
            if(w!=shW||h!=shH||shAccent!=capColor(CAP_TAB)||shTrans!=capTrans(CAP_TAB)){
                shW=w;shH=h;shAccent=capColor(CAP_TAB);shTrans=capTrans(CAP_TAB);
                float of=capsuleOpacityFor(CAP_TAB); // selected tab capsule only; bar unchanged
                // (no clipPath: hardware tessellation facets the rim)
                // v15.9: near-opaque pill body (was 0x66-0x80):
                // the sliding pill smeared tab labels through it.
                bodySh=new LinearGradient(0,0,w,h,(darkTheme()||pixelTheme())
                    ?new int[]{scaleAlpha(0xF21E3A34,of),alphaC(mixC(capColor(CAP_TAB),0xFF0B241C,0.45f),(int)(0xF2*of)),scaleAlpha(0xF2142E28,of)}
                    :new int[]{scaleAlpha(0xE8FFFFFF,of),alphaC(mixC(capColor(CAP_TAB),0xFFFFFFFF,0.82f),(int)(0xD9*of)),scaleAlpha(0xE0FFFFFF,of)},null,Shader.TileMode.CLAMP); // v17.40 pixel: solid dark-green tile, not washed white
                // clear-glass tint (linear only: radial facets into a
                // polygon on the owner's GPU)
                tintSh=new LinearGradient(0,0,0,h,
                    new int[]{0x59FFFFFF,0x14FFFFFF,0x33FFFFFF},
                    new float[]{0f,0.55f,1f},Shader.TileMode.CLAMP);
                // v17.13 fine rim: bright only at top-left light source,
                // fading to near-invisible at sides/bottom - no thick
                // uniform white frame on the enlarged capsule.
                rimSh=new LinearGradient(0,0,w*0.85f,h,
                    new int[]{0xB8FFFFFF,0x59FFFFFF,0x1AFFFFFF,0x40FFF3F8},
                    new float[]{0f,0.32f,0.72f,1f},Shader.TileMode.CLAMP);
                hiSh=null;
            }
            // v17.09: no offset shadow layers - they read as a second capsule behind the enlarged pill
            p.setStyle(Paint.Style.FILL);
            // v16.66: selected tab pill = liquid glass lens.
            boolean liquid=false;
            if(android.os.Build.VERSION.SDK_INT>=33){
                float of=capsuleOpacityFor(CAP_TAB);
                try{liquid=LiquidGlass.drawSurfaceXY(c,p,rf,radX,radY,
                    pixelTheme()?0xFF1E3A34:(darkTheme()?0xFF2A3448:0xFFFFFFFF),
                    pixelTheme()?mixC(capColor(CAP_TAB),0xFF0B241C,0.45f):(darkTheme()?mixC(capColor(CAP_TAB),0xFF10141F,0.55f):mixC(capColor(CAP_TAB),0xFFFFFFFF,0.82f)),
                    pixelTheme()?0xFF142E28:(darkTheme()?0xFF232B3D:0xFFFFFFFF),(pixelTheme()?0.97f:0.88f)*of*(1f-0.42f*lift),
                    pixelTheme()?0xFF16213F:tintC(0.93f),pixelTheme()?0xFF101A3A:tintC(0.84f),
                    pixelTheme()?0xFF2456A6:accent(),pixelTheme()?0xFF5B3FA8:clash(),dp(1),lift);}
                catch(Throwable t){liquid=false;}
                p.setColor(0xFFFFFFFF);p.setShader(null);
            }
            if(!liquid){
            p.setAlpha((int)(255*(1f-0.42f*lift)));
            p.setShader(bodySh);
            c.drawRoundRect(rf,radX,radY,p);
            p.setShader(tintSh);
            c.drawRoundRect(rf,radX,radY,p);
            p.setAlpha(255);
            }
            // v13.1 毛玻璃: grain + 顶部高光 on the tab capsule too
            if(hiSh==null)hiSh=new LinearGradient(0,0,0,h*0.5f,
                new int[]{0x59FFFFFF,0x00FFFFFF},null,Shader.TileMode.CLAMP);
            if(!liquid){p.setShader(hiSh);
            c.drawRoundRect(rf,radX,radY,p);}
            // rim light (v17.14: skipped while lifted - lift rim replaces it)
            if(lift<=0.01f){
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(Math.max(0.7f,dp(1)*0.65f)); // v17.13 hairline
            p.setShader(rimSh);
            float sw=p.getStrokeWidth()/2;
            c.drawRoundRect(new RectF(rf.left+sw,rf.top+sw,rf.right-sw,rf.bottom-sw),Math.max(0f,radX-sw),Math.max(0f,radY-sw),p);
            }
            p.setStyle(Paint.Style.FILL); p.setShader(null);
            if(lift>0.01f){
                // v17.14 owner: enlarged capsule grey/foggy, weird border,
                // broken white line. Cause: near-opaque slate fill + white
                // radial fog pools + stacked/clipped edge strokes (clip
                // bands cut the rim into discontinuous segments). Now:
                // body fades to transparent glass as it lifts, no fog,
                // ONE continuous hairline rim drawn in a single stroke
                // all the way round - vertical gradient only (bright top
                // arc, softer sides, faint blue bottom arc) so alpha
                // never drops out and the line never breaks.
                float u=dp(1);
                p.setStyle(Paint.Style.FILL);
                // v17.15 owner: transparent glass + reflection light.
                // Clear diagonal specular band sweeping across the
                // capsule (shifts with drag velocity), bright core
                // feathered to fully transparent - reflection, not fog.
                // v17.17 real-time reflection: light position/intensity/
                // angle recomputed every frame from drag position
                // (centre across the bar) + velocity, so the reflection
                // slides and tilts live as the capsule moves - no white
                // line, only soft filled light.
                // v17.18 owner: 光线反射要自然，要真实，实时渲染。
                // Physical model, recomputed every frame: ONE fixed
                // light source above-left of the bar; as the glass
                // capsule slides under it, the specular reflection
                // travels across the surface opposite the motion
                // (mirror geometry), strongest where the curved top
                // faces the light and falling off smoothly (gaussian
                // profile, no hard band edges). Velocity barely
                // matters in reality, so it only nudges intensity.
                // Layers, all soft fills (no white line/stroke):
                //  1 broad ambient sheen, 2 tight specular lobe,
                //  3 top-curvature highlight, 4 faint bottom bounce
                //  tinted by the theme, 5 fresnel edge glow.
                // v17.23: no colour bleed / no reflection
                // soft dark silhouette only, defines transparent glass
                p.setStyle(Paint.Style.STROKE);p.setShader(null);
                p.setColor(darkTheme()?Color.argb((int)(lift*0x26),0,0,0):Color.argb((int)(lift*0x40),90,70,85));
                p.setStrokeWidth(Math.max(0.9f,u*0.9f));
                {float in0=p.getStrokeWidth()/2;
                c.drawRoundRect(new RectF(rf.left+in0,rf.top+in0,rf.right-in0,rf.bottom-in0),Math.max(0f,radX-in0),Math.max(0f,radY-in0),p);}
                p.setStyle(Paint.Style.FILL);p.setShader(null);p.setColor(0xFFFFFFFF);
            }
            if(pixelTheme()||cartoonTheme()){
                p.setStyle(Paint.Style.STROKE);p.setShader(null);
                p.setStrokeWidth(dp(pixelTheme()?2f:1.8f));
                p.setColor(pixelTheme()?0xFF39D98A:0xFF20242B); // v17.40 defined pixel edge
                float inset=p.getStrokeWidth()/2f;
                c.drawRoundRect(new RectF(rf.left+inset,rf.top+inset,rf.right-inset,rf.bottom-inset),Math.max(0f,radX-inset),Math.max(0f,radY-inset),p);
                p.setStyle(Paint.Style.FILL);p.setColor(0xFFFFFFFF);
            }
        }
    }

    // Liquid segmented control pill; query segment enlarged
    // capsule matches bottom bar exactly (v17.23).
    class SegPillView extends View{
        int color=accent(); int group=CAP_SEL; Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        float lift=0f; float velN=0f; boolean noWhiteRim=false; boolean conformTrack=false; // v17.25 query pill arc concentric with track
        Shader fillSh,glossSh,rimSh,hiSh; float shW=0,shH=0; int shColor=0; float shTrans=-1f;
        SegPillView(){super(MainActivity.this);}
        protected void onDraw(Canvas c){
            float w=getWidth(),h=getHeight(); if(w<=0||h<=0)return;
            float rad=pixelTheme()?dp(8):h/2f; RectF rf=new RectF(1,1,w-1,h-1);
            // v17.25 (owner: 放大胶囊边框弧度要符合栏的边框弧度):
            // track is glassSoft(18).asCard() = 23dp corner radius.
            // At rest the pill sits ~5dp inside it, so its arc is the
            // concentric inner arc 23-5=18dp; enlarged it overflows
            // the track, so its arc is 23dp+overflow - same centre,
            // parallel arcs. View scaleX/scaleY would stretch a
            // circular radius into a tall ellipse (the screenshot's
            // bulging round ends), so pre-compensate: draw with
            // elliptical radii R/scaleX, R/scaleY and the on-screen
            // arc is a true circle of radius R matching the track.
            float radX=rad,radY=rad;
            if(conformTrack){
                float sx=Math.max(0.5f,getScaleX()),sy=Math.max(0.5f,getScaleY());
                float trackR=dp(23);
                float parentH=(getParent() instanceof View)?((View)getParent()).getHeight():h;
                float centreY=getTop()+h/2f;
                float overTop=Math.max(0f,h*sy/2f-centreY);
                float overBot=Math.max(0f,centreY+h*sy/2f-parentH);
                float over=(overTop+overBot)/2f;
                // v17.82 owner: segment enlarged capsule arc must fit
                // track like bottom bar (stadium radius = half height,
                // concentric with track ends), not 23dp card arc.
                radY=h/2f;
                radX=Math.min(w/2f,(h/2f)*sy/sx);
                if(pixelTheme()){radX=Math.min(radX,dp(8));radY=Math.min(radY,dp(8));}
            }
            // v17.78 owner: ALL enlarged capsules (query/record too)
            // top/bottom must be one complete arc, no flat straight
            // run. Morph both radii toward full ellipse with lift;
            // rest shape (incl. conform-track arc) unchanged.
            // v17.80 iOS26 stadium: keep capsule radii, scale does the enlargement
            if(w!=shW||h!=shH){shW=w;shH=h;shColor=0;
                glossSh=new LinearGradient(0,0,w*0.4f,h,
                    new int[]{0x14FFFFFF,0x08FFFFFF,0x00FFFFFF},new float[]{0f,0.5f,1f},Shader.TileMode.CLAMP);
                // v17.104 owner: segment pill white outline like bottom bar
                rimSh=new LinearGradient(0,0,w*0.85f,h,
                    new int[]{0xD9FFFFFF,0x99FFFFFF,0x66FFFFFF,0x80FFF3F8},
                    new float[]{0f,0.32f,0.72f,1f},Shader.TileMode.CLAMP);
                hiSh=null;
            }
            if(color!=shColor||shTrans!=capTrans(group)){shColor=color;shTrans=capTrans(group);
                int rgb=color&0x00FFFFFF; float of=capsuleOpacityFor(group);
                fillSh=new LinearGradient(0,0,0,h,
                    new int[]{scaleAlpha(0xFF000000|rgb,of),scaleAlpha(0xFF000000|rgb,of),
                        scaleAlpha(blendCol(0xFF000000|rgb,0xFF000000,0.18f),of)},null,Shader.TileMode.CLAMP);
            }
            p.setStyle(Paint.Style.FILL);
            boolean liquid=false;
            if(android.os.Build.VERSION.SDK_INT>=33){
                int rgb2=color&0x00FFFFFF;
                try{liquid=conformTrack
                    ?LiquidGlass.drawSurfaceXY(c,p,rf,radX,radY,
                    mixC(0xFF000000|rgb2,0xFFFFFFFF,0.08f),0xFF000000|rgb2,
                    blendCol(0xFF000000|rgb2,0xFF000000,0.18f),
                    capsuleOpacityFor(group)*(1f-0.42f*lift),
                    tintC(0.93f),tintC(0.84f),accent(),clash(),dp(1),lift)
                    :LiquidGlass.drawSurfaceXY(c,p,rf,radX,radY,
                    mixC(0xFF000000|rgb2,0xFFFFFFFF,0.08f),0xFF000000|rgb2,
                    blendCol(0xFF000000|rgb2,0xFF000000,0.18f),
                    capsuleOpacityFor(group)*(1f-0.42f*lift),
                    tintC(0.93f),tintC(0.84f),accent(),clash(),dp(1),lift);}
                catch(Throwable t){liquid=false;}
                p.setColor(0xFFFFFFFF);p.setShader(null);
            }
            if(!liquid){
            p.setAlpha((int)(255*(1f-0.42f*lift)));
            p.setShader(fillSh);
            c.drawRoundRect(rf,radX,radY,p);
            p.setShader(glossSh);
            c.drawRoundRect(rf,radX,radY,p);
            p.setAlpha(255);
            }
            if(hiSh==null)hiSh=new LinearGradient(0,0,0,h*0.5f,
                new int[]{0x1FFFFFFF,0x00FFFFFF},null,Shader.TileMode.CLAMP);
            if(!liquid){p.setShader(hiSh);
            c.drawRoundRect(rf,radX,radY,p);}
            if(!pixelTheme()&&!cartoonTheme()){ // v17.104 white outline like bottom nav pill, rest + enlarged
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(Math.max(1.1f,dp(1)*1.0f));
            p.setShader(rimSh);
            float sw=p.getStrokeWidth()/2;
            c.drawRoundRect(new RectF(rf.left+sw,rf.top+sw,rf.right-sw,rf.bottom-sw),Math.max(0f,radX-sw),Math.max(0f,radY-sw),p);
            }
            p.setStyle(Paint.Style.FILL); p.setShader(null);
            // v17.104 lifted: white outline above stays (no dark silhouette double edge)
            if(pixelTheme()||cartoonTheme()){
                p.setStyle(Paint.Style.STROKE);p.setShader(null);
                p.setStrokeWidth(dp(pixelTheme()?2f:1.8f));
                p.setColor(pixelTheme()?0xFF07101F:0xFF20242B);
                float inset=p.getStrokeWidth()/2f;
                c.drawRoundRect(new RectF(rf.left+inset,rf.top+inset,rf.right-inset,rf.bottom-inset),
                    Math.max(0f,radX-inset),Math.max(0f,radY-inset),p);
                p.setStyle(Paint.Style.FILL);p.setColor(0xFFFFFFFF);
            }
        }
    }
    // v17.37 (owner: 加号正中间): text glyph centring depends on
    // font metrics (fullwidth ＋ sat off-centre). Draw the plus as
    // two bars centred exactly in the visible button rect.
    class FabButton extends Button{
        FabButton(){super(MainActivity.this);}
        protected void onDraw(Canvas c){
            super.onDraw(c);
            // v17.40: snap centre/thickness to whole pixels - fractional
            // bar edges anti-alias unevenly and the plus reads crooked
            // (歪), worst on the square pixel button. Pixel theme gets
            // square-ended chunky arms matching the tile UI.
            float cx=Math.round(getWidth()/2f),cy=Math.round(getHeight()/2f);
            float th=Math.max(2f,Math.round(dp(pixelTheme()?4.5f:3.5f)));
            if(((int)th)%2!=0)th+=1f;
            float arm=Math.round(dp(pixelTheme()?11f:10.5f));
            float rr=pixelTheme()?0f:th/2f;
            Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setColor(fabPlusColor());
            c.drawRoundRect(new RectF(cx-arm,cy-th/2f,cx+arm,cy+th/2f),rr,rr,p);
            c.drawRoundRect(new RectF(cx-th/2f,cy-arm,cx+th/2f,cy+arm),rr,rr,p);
        }
    }
    class SegState{
        SegPillView pill; TextView[] tvs; int sel; int[] colors; int[] groups; boolean placed=false; ValueAnimator anim;
        FrameLayout box; LinearLayout segRow; java.util.function.IntConsumer onPick; boolean dragGlass=false;
        boolean segDragging=false,segPhysOn=false,segDragVibrated=false; int segHover=-1; float segPhysX=0,segPhysV=0,segTarget=0,segDownX=0; long segDownAt=0,segPhysLastAt=0; Runnable segPhysRun;
    }
    // v14.5: each segment slot names its capsule group （选中/支出/
    // 收入...), so every slot is separately tunable in 界面颜色.
    FrameLayout makeSegment(String[] names,int sel,int[] groups,java.util.function.IntConsumer onPick){
        return makeSegment(names,sel,groups,onPick,false);
    }
    FrameLayout makeSegment(String[] names,int sel,int[] groups,java.util.function.IntConsumer onPick,boolean dragGlass){
        int[] colors=new int[groups.length];
        for(int i=0;i<groups.length;i++)colors[i]=capColor(groups[i]);
        final SegState st=new SegState(); st.sel=sel; st.colors=colors; st.groups=groups; st.onPick=onPick; st.dragGlass=dragGlass;
        FrameLayout box=new FrameLayout(this);
        box.setBackground((dragGlass?glassSoft(34):glassSoft(18).asCard()).asTrack()); // v17.94 stadium track; v17.103 unified track boundary all themes
        box.setElevation(0); // v17.103 no theme-dependent elevation shadow shifting the visible track edge
        st.pill=new SegPillView(); st.pill.color=colors[sel]; st.pill.group=groups[sel]; st.pill.noWhiteRim=dragGlass; st.pill.conformTrack=dragGlass; st.box=box;
        if(dragGlass){box.setClipChildren(false);box.setClipToPadding(false);st.pill.setTranslationZ(dp(10));}
        FrameLayout.LayoutParams pp=new FrameLayout.LayoutParams(dp(60),dp(44));
        pp.topMargin=0; pp.leftMargin=0; pp.gravity=Gravity.CENTER_VERTICAL; box.addView(st.pill,pp); // v17.98 gravity-centred: top/bottom gaps truly equal
        LinearLayout row=new LinearLayout(this); row.setPadding(dp(3),dp(3),dp(3+capReserveR()),dp(3)); // v17.103 uniform 3dp gap all round, concentric arc (track r25 - pill r22 = 3)
        // v17.24: pill translationZ (for overflow) put it above labels,
        // covering 全部/支出/收入 text. Labels row sits above pill.
        if(dragGlass){row.setClipChildren(false);row.setClipToPadding(false);row.setTranslationZ(dp(20));}
        st.tvs=new TextView[names.length];
        for(int i=0;i<names.length;i++){final int idx=i;
            TextView t=tv(names[i],14,i==sel?capTextColor(groups[i]):SUB,true);
            t.setGravity(Gravity.CENTER); t.setSingleLine(true); t.setIncludeFontPadding(false);
            t.setPadding(0,0,0,0); // v17.39 fixed-height label, gravity centres text
            // No pressAnim on segment labels: squashing the label while
            // the pill slides deformed the text (owner video). Refill
            // runs BEFORE the slide starts so the heavy list/chip rebuild
            // lands in the tap frame instead of stalling the pill's
            // first animation frame (the visible 卡顿一下).
            if(dragGlass){
                // v17.19: press-and-drag like bottom bar, no long-press
                t.setHapticFeedbackEnabled(false); // v17.53 no OS long-press pulse stacking
                t.setOnTouchListener((v,e)->{segDragTouch(st,idx,e);return true;});
            }else{
            t.setOnClickListener(v->{ if(st.sel!=idx){ hapticTick(); int old=st.sel; st.sel=idx;
                onPick.accept(idx); slideSegment(st,old,idx);} });
            }
            st.tvs[i]=t;
            LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(0,-1,1);
            bp.setMargins(0,0,0,0); row.addView(t,bp); // v17.83 contiguous slots like bottom bar, pill = slot width
        }
        st.segRow=row; box.setMinimumHeight(dp(50)); box.addView(row,new FrameLayout.LayoutParams(-1,dp(50))); // v17.99 all themes: track 50dp exactly
        box.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,orr,ob)->centerSegPill(st)); // v17.97 keep top/bottom gaps equal on every relayout
        box.post(()->placeSegment(st,false));
        return box;
    }

    // v17.19 query 全部/支出/收入: same effect as bottom bar -
    // press (no long-press) and drag, elastic enlarged transparent
    // glass capsule overflowing the segment box, real-time
    // reflection, no white line, inertia fling on release.
    void invalidateAncestors(View v){for(View a=v;a!=null;a=a.getParent()instanceof View?(View)a.getParent():null)a.invalidate();}
    float segCenter(SegState st,int i){View t=st.tvs[i];return t.getLeft()+t.getWidth()/2f;}
    int segSlot(SegState st,float center){
        int best=0;float bd=1e9f;
        for(int i=0;i<st.tvs.length;i++){float d=Math.abs(segCenter(st,i)-center);if(d<bd){bd=d;best=i;}}
        return best;
    }
    void segHoverPaint(SegState st,int hover){
        // v17.54 (owner: 滑动到一个地方另外两个闪一下): scale only.
        // Label colours are owned by the physics loop, which blends
        // them by pill distance every frame; snapping them here to
        // full/SUB for one frame before the next physics frame
        // re-blended them was the visible flash on the other labels.
        for(int i=0;i<st.tvs.length;i++){
            st.tvs[i].setPivotX(st.tvs[i].getWidth()/2f);
            st.tvs[i].setPivotY(st.tvs[i].getHeight()/2f);
            float sc=i==hover?1.18f:1f;
            st.tvs[i].animate().cancel();
            st.tvs[i].animate().scaleX(sc).scaleY(sc).setDuration(160)
                .setInterpolator(new OvershootInterpolator(1.6f)).start();}
    }
    void segDragTouch(SegState st,int idx,MotionEvent e){
        View cell=st.tvs[idx];
        float boxX=cell.getLeft()+e.getX();
        switch(e.getActionMasked()){
        case MotionEvent.ACTION_DOWN:{
            if(cell.getParent()!=null)cell.getParent().requestDisallowInterceptTouchEvent(true);
            st.segDownX=boxX;st.segDownAt=android.os.SystemClock.uptimeMillis();
            st.segDragging=true;st.segHover=st.sel;st.segDragVibrated=false; // v17.53 hover starts at pill's slot: pressing another slot pulsed once leaving + once arriving = felt twice
            if(st.anim!=null)st.anim.cancel();
            st.pill.animate().cancel();
            centerSegPill(st); // v17.97 enlarged overflow equal above/below
            st.pill.setPivotX(st.pill.getWidth()/2f);st.pill.setPivotY(st.pill.getHeight()/2f);
            st.pill.setLayerType(View.LAYER_TYPE_NONE,null); // no hardware ghost
            final SegPillView lp=st.pill;
            ValueAnimator la=ValueAnimator.ofFloat(lp.lift,1f);
            la.setDuration(200);la.setInterpolator(new DecelerateInterpolator(1.6f));
            la.addUpdateListener(an->{lp.lift=(Float)an.getAnimatedValue();lp.invalidate();
                if(st.box!=null)invalidateAncestors(st.box);});
            la.start();
            st.segPhysX=st.pill.getTranslationX()+st.pill.getWidth()/2f;st.segPhysV=0;
            st.segTarget=Math.max(segCenter(st,0),Math.min(segCenter(st,st.tvs.length-1),boxX));
            st.segPhysLastAt=android.os.SystemClock.uptimeMillis();
            st.pill.animate().scaleX(1.22f).scaleY(1.48f).setDuration(230) // v17.94 enlarged scale = bottom bar
                .setInterpolator(new OvershootInterpolator(1.6f))
                .setUpdateListener(an->lp.invalidate()).start();
            startSegPhysics(st);
            segHoverPaint(st,idx);
            break;}
        case MotionEvent.ACTION_MOVE:{
            if(st.segDragging)
                st.segTarget=Math.max(segCenter(st,0),Math.min(segCenter(st,st.tvs.length-1),boxX));
            break;}
        case MotionEvent.ACTION_UP:case MotionEvent.ACTION_CANCEL:{
            boolean wasDrag=st.segDragging;st.segDragging=false;
            final SegPillView lp=st.pill;
            ValueAnimator la=ValueAnimator.ofFloat(lp.lift,0f);
            la.setDuration(260);la.setInterpolator(new DecelerateInterpolator(1.6f));
            la.addUpdateListener(an->{lp.lift=(Float)an.getAnimatedValue();lp.invalidate();
                if(st.box!=null)invalidateAncestors(st.box);});
            la.start();
            for(TextView t:st.tvs)t.animate().scaleX(1f).scaleY(1f).setDuration(180).start();
            stopSegPhysics(st);
            int target=st.sel;
            if(wasDrag&&e.getActionMasked()==MotionEvent.ACTION_UP){
                float proj=st.segPhysX+st.segPhysV*0.16f; // inertia fling
                target=segSlot(st,proj);
                if(android.os.SystemClock.uptimeMillis()-st.segDownAt<180&&Math.abs(boxX-st.segDownX)<dp(10))target=idx;
            }
            if(target!=st.sel){if(!st.segDragVibrated)hapticDragSingle();int old=st.sel;st.sel=target;
                if(st.onPick!=null)st.onPick.accept(target);
                slideSegment(st,old,target);}
            else slideSegment(st,st.sel,st.sel);
            break;}
        }
    }
    void startSegPhysics(final SegState st){
        if(st.segPhysOn)return;st.segPhysOn=true;st.segPhysLastAt=android.os.SystemClock.uptimeMillis();
        st.segPhysRun=new Runnable(){public void run(){
            if(!st.segPhysOn)return;
            long now=android.os.SystemClock.uptimeMillis();
            float dt=Math.min(0.032f,Math.max(0.001f,(now-st.segPhysLastAt)/1000f));st.segPhysLastAt=now;
            float k=260f,c=2f*0.62f*(float)Math.sqrt(k); // elastic, same as tab bar
            float a=k*(st.segTarget-st.segPhysX)-c*st.segPhysV;
            st.segPhysV+=a*dt;st.segPhysX+=st.segPhysV*dt;
            float minC=segCenter(st,0),maxC=segCenter(st,st.tvs.length-1);
            if(st.segPhysX<minC){st.segPhysX=minC;st.segPhysV*=-0.35f;}
            if(st.segPhysX>maxC){st.segPhysX=maxC;st.segPhysV*=-0.35f;}
            st.pill.setTranslationX(st.segPhysX-st.pill.getWidth()/2f);
            float speed=Math.abs(st.segPhysV);
            float stretch=Math.min(0.26f,speed/Math.max(1f,dp(2200)));
            float lag=Math.min(0.10f,Math.abs(st.segTarget-st.segPhysX)/Math.max(1f,dp(900)));
            st.pill.setScaleX(1.22f+Math.min(0.34f,stretch+lag));
            st.pill.setScaleY(Math.max(1.10f,1.48f-stretch*0.45f-lag*0.25f)); // v17.94 same deformation as bottom bar
            st.pill.setRotation(Math.max(-2.2f,Math.min(2.2f,st.segPhysV/Math.max(1f,dp(700)))));
            st.pill.velN=Math.max(-1f,Math.min(1f,st.segPhysV/Math.max(1f,dp(1400))));
            // v17.21 colour rendered live from exact position:
            // piecewise blend between neighbouring slot centres
            // (全部蓝 -> 支出红 -> 收入绿), recomputed every frame,
            // labels blend by distance too - no jump on release.
            int slot=segSlot(st,st.segPhysX);
            float x=st.segPhysX;
            int lo=0; while(lo<st.tvs.length-2&&x>segCenter(st,lo+1))lo++;
            float span=segCenter(st,lo+1)-segCenter(st,lo);
            float cf=span>0?Math.max(0f,Math.min(1f,(x-segCenter(st,lo))/span)):0f;
            st.pill.color=blendCol(st.colors[lo],st.colors[lo+1],cf);
            st.pill.group=st.groups[cf<0.5f?lo:lo+1];
            for(int i=0;i<st.tvs.length;i++){
                float d=Math.abs(x-segCenter(st,i))/Math.max(1f,span);
                float wgt=Math.max(0f,1f-d);
                st.tvs[i].setTextColor(blendCol(SUB,capTextColor(st.groups[i]),wgt));}
            st.pill.invalidate();
            if(st.box!=null)invalidateAncestors(st.box);
            if(slot!=st.segHover&&Math.abs(x-segCenter(st,slot))<span*0.30f){st.segHover=slot;st.segDragVibrated=true;hapticDragSingle();segHoverPaint(st,slot);} // v17.53 hysteresis: spring overshoot crossing boundary back must not pulse again
            dragHandler.postDelayed(this,16);
        }};
        dragHandler.post(st.segPhysRun);
    }
    void stopSegPhysics(SegState st){
        st.segPhysOn=false;
        if(st.segPhysRun!=null)dragHandler.removeCallbacks(st.segPhysRun);
        st.pill.animate().rotation(0f).setDuration(200).start();
        st.pill.velN=0f;
    }
    // v17.97 (owner: 放大胶囊上下间距不一致): centre the segment
    // pill in the ACTUAL track height, sub-pixel exact, and keep it
    // centred whenever the track re-lays out (dialog resize / theme
    // rebuild changed box height after the one-shot placeSegment,
    // leaving a stale topMargin = unequal top/bottom gaps, worse
    // enlarged). Enlarged scale pivots on the exact centre, so the
    // overflow above and below the track stays equal too.
    void centerSegPill(SegState st){
        // v17.98 (owner: 上下间距还是不一样): margin arithmetic left
        // a stale offset; lock the pill with CENTER_VERTICAL gravity
        // and zero translationY so the layout itself centres it in
        // the 50dp track - top gap == bottom gap by construction,
        // enlarged scale pivots on the exact centre.
        if(st==null||st.pill==null)return;
        FrameLayout.LayoutParams lp=(FrameLayout.LayoutParams)st.pill.getLayoutParams();
        if(lp==null)return;
        int pillH=dp(44);
        // v17.99 (owner: 换主题后间距不一致): theme rebuild could
        // leave track/pill sizes from previous theme layout. Force
        // every theme identical: track 50, pill 44, gaps 3/3.
        if(st.box!=null&&st.box.getMinimumHeight()!=dp(50))st.box.setMinimumHeight(dp(50));
        if(st.segRow!=null){FrameLayout.LayoutParams rp=(FrameLayout.LayoutParams)st.segRow.getLayoutParams();
            if(rp!=null&&(rp.height!=dp(50)||rp.topMargin!=0||rp.bottomMargin!=0)){rp.height=dp(50);rp.topMargin=0;rp.bottomMargin=0;st.segRow.setLayoutParams(rp);}
            if(st.segRow.getPaddingLeft()!=dp(3)||st.segRow.getPaddingTop()!=dp(3)||st.segRow.getPaddingRight()!=dp(3)||st.segRow.getPaddingBottom()!=dp(3))st.segRow.setPadding(dp(3),dp(3),dp(3),dp(3));} // v17.103 L/R/T/B gaps all 3dp
        boolean changed=lp.height!=pillH||lp.topMargin!=0||lp.bottomMargin!=0||lp.gravity!=Gravity.CENTER_VERTICAL;
        if(changed){lp.height=pillH;lp.topMargin=0;lp.bottomMargin=0;lp.gravity=Gravity.CENTER_VERTICAL;st.pill.setLayoutParams(lp);}
        if(st.pill.getTranslationY()!=0f)st.pill.setTranslationY(0f); // v17.103 no offset hack: gravity-centred, top gap == bottom gap == 3dp
        st.pill.setPivotY(pillH/2f);
    }
    void placeSegment(SegState st,boolean animate){
        if(st.tvs==null||st.sel>=st.tvs.length)return;
        View t=st.tvs[st.sel]; if(t.getWidth()<=0){t.post(()->placeSegment(st,animate));return;}
        FrameLayout.LayoutParams lp=(FrameLayout.LayoutParams)st.pill.getLayoutParams();
        int w=Math.max(dp(30),t.getWidth()); // v17.83 pill = slot width, 2dp to track edge like bottom bar
        // v17.35 (owner: 卡通全部/支出/收入胶囊上下间隔一致):
        // fixed 5dp top margin assumed a 50dp track, but the track
        // height follows label text metrics, so the bottom gap grew.
        // Centre the pill in the VISIBLE track (height minus the
        // cartoon shadow reserve) once laid out: equal top/bottom.
        centerSegPill(st); // v17.97 exact equal top/bottom gaps
        if(lp.width!=w){lp.width=w; st.pill.setLayoutParams(lp);}
        float targetX=t.getLeft();
        if(!animate||!st.placed){st.pill.animate().cancel();
            st.pill.setTranslationX(targetX);st.pill.setScaleX(1f);st.pill.setScaleY(1f);st.pill.setRotation(0f);st.placed=true;return;} // v17.40 never rest tilted
    }
    void slideSegment(final SegState st,int old,int idx){
        View t=st.tvs[idx]; if(t.getWidth()<=0){placeSegment(st,false);return;}
        FrameLayout.LayoutParams lp=(FrameLayout.LayoutParams)st.pill.getLayoutParams();
        int w=Math.max(dp(30),t.getWidth()); // v17.83 pill = slot width, 2dp to track edge like bottom bar
        final float fromX=st.pill.getTranslationX(), toX=t.getLeft();
        final int fromW=lp.width;
        final int fromColor=st.pill.color, toColor=st.colors[idx];
        // v17.54: capture every label's current (possibly mid-drag
        // blended) colour and blend from there - restarting from
        // SUB/full snapped 支出/收入 for one frame (the flash), and
        // the third label used to hold its drag blend then snap to
        // SUB at animation end.
        final int[] fromLabel=new int[st.tvs.length];
        for(int i=0;i<st.tvs.length;i++)fromLabel[i]=st.tvs[i].getCurrentTextColor();
        final float fromSX=st.pill.getScaleX(), fromSY=st.pill.getScaleY(), fromRot=st.pill.getRotation(); // v17.19 settle scale; v17.40 settle tilt in-slide
        st.pill.group=st.groups[idx];
        float dist=Math.abs(toX-fromX);
        // iOS liquid-glass capsule (owner 2026-12-26: 胶囊切换要有
        // 惯性、挤压和变形,像苹果系统). Real under-damped spring
        // (zeta 0.72): the pill overshoots its slot by ~4% of the
        // travel and settles back - visible inertia. Deformation is
        // velocity-driven, not a canned bell: at peak speed it
        // stretches ~1.10x along travel and squeezes to ~0.945 tall;
        // in the overshoot it compresses to ~0.96x / 1.025 tall, then
        // relaxes. (The old 1.30x/0.90 jelly was夸张; v11.2's 1.05x
        // hint was too stiff to feel.) Longer hops deform a bit more.
        final float amp=st.dragGlass?0.07f+Math.min(0.04f,dist/Math.max(1f,t.getWidth())*0.02f)
            :0.075f+Math.min(0.045f,dist/Math.max(1f,t.getWidth())*0.025f); // v17.23 drag segment = bottom-bar settle
        final float minX=st.tvs[0].getLeft();
        final float maxX=st.tvs[st.tvs.length-1].getLeft();
        // Cancel the previous slide animator itself: pill.animate().cancel()
        // never stopped it, so rapid taps stacked competing animators that
        // fought over translation/scale/colour (ghosting + deformation).
        if(st.anim!=null)st.anim.cancel();
        st.pill.animate().cancel();
        centerSegPill(st); // v17.97 settle centred
        st.pill.setPivotX(fromW/2f); st.pill.setPivotY(st.pill.getHeight()/2f);
        ValueAnimator slide=ValueAnimator.ofFloat(0f,1f);
        st.anim=slide;
        slide.setDuration(st.dragGlass?520:430);
        final IosSpring spring=st.dragGlass?new IosSpring(0.62f,12.5f):new IosSpring(0.72f,11f);
        slide.setInterpolator(spring);
        st.pill.setLayerType(st.dragGlass?View.LAYER_TYPE_NONE:View.LAYER_TYPE_HARDWARE,null); // v17.23 no ghost, same as bottom
        slide.addUpdateListener(an->{
            float f=(Float)an.getAnimatedValue();
            float vn=Math.max(-0.1f,Math.min(1f,springVel(spring,an.getAnimatedFraction())/5f));
            float over=Math.max(0f,f-1f);
            // Clamp travel to the end slots: overshooting into the
            // box edge reads as squeezing against the wall (the
            // compression below still plays), never clipped flat.
            float x=fromX+(toX-fromX)*f;
            st.pill.setTranslationX(Math.max(minX,Math.min(maxX,x)));
            float wScale=fromW>0?(fromW+(w-fromW)*Math.min(1f,f))/fromW:1f;
            float blend=Math.min(1f,Math.max(0f,f)*1.6f);
            st.pill.setScaleX(fromSX+(wScale*(1f+amp*vn-1.1f*over)-fromSX)*blend);
            st.pill.setScaleY(fromSY+((1f-0.55f*amp*vn+0.65f*over)-fromSY)*blend);
            st.pill.setRotation(fromRot*(1f-Math.min(1f,Math.max(0f,f))));
            st.pill.color=blendCol(fromColor,toColor,Math.min(1f,f));
            // Label colours settle in the first ~45% of travel: blending
            // over the whole slide left half-white text on light glass
            // (the 重影 look) long after the pill had arrived.
            float cf=Math.max(0f,Math.min(1f,f*2.2f));
            for(int i=0;i<st.tvs.length;i++)
                st.tvs[i].setTextColor(blendCol(fromLabel[i],
                    i==idx?capTextColor(st.groups[idx]):SUB,cf));
            st.pill.invalidate(); if(st.box!=null)invalidateAncestors(st.box);
        });
        slide.addListener(new AnimatorListenerAdapter(){
            public void onAnimationEnd(Animator an){
                if(st.anim!=slide)return; // superseded by a newer tap
                st.anim=null;
                st.pill.setTranslationX(toX); st.pill.color=toColor;
                FrameLayout.LayoutParams l2=(FrameLayout.LayoutParams)st.pill.getLayoutParams();
                if(l2.width!=w){l2.width=w; st.pill.setLayoutParams(l2);}
                st.pill.setScaleX(1f); st.pill.setScaleY(1f); st.pill.setRotation(0f);
                st.pill.setPivotX(w/2f);
                st.pill.setLayerType(View.LAYER_TYPE_NONE,null);
                for(int i=0;i<st.tvs.length;i++)
                    st.tvs[i].setTextColor(i==idx?capTextColor(st.groups[idx]):SUB);
                st.pill.invalidate();
            }});
        slide.start();
    }
    // Instant switch refresh (owner 2026-12-26: query 全部/支出/收入
    // list lagged with old-text ghosting). The previous version faded
    // old content out for 150ms BEFORE refilling, then faded/staggered
    // new rows in over 400ms, so the summary and list trailed the
    // segment pill and old text overlapped new text mid-switch. Now the
    // refill runs synchronously in the same frame as the tap: no fade,
    // no stagger, no snapshot, no height tween - old views are removed
    // and new views are fully opaque before the next frame is drawn.
    // Applies to every caller: query type, analysis 周/月/年 and
    // 支出/收入, calendar day bills, and 记一笔 支出/收入.
    class CrossState{ValueAnimator anim;FrameLayout wrap;int gen;}
    final java.util.HashMap<View,CrossState> crossStates=new java.util.HashMap<>();
    int crossGen=0;
    void crossFadeContent(final LinearLayout box,final int dir,final Runnable refill){
        if(box==null){refill.run();return;}
        CrossState prev=crossStates.remove(box);
        if(prev!=null&&prev.anim!=null)prev.anim.cancel();
        box.animate().cancel();
        // clear any half-animated state a previous build/switch left
        box.setAlpha(1f);box.setTranslationX(0f);box.setTranslationY(0f);
        box.setScaleX(1f);box.setScaleY(1f);
        box.setLayerType(View.LAYER_TYPE_NONE,null);
        resetStagger(box);
        // unwrap a leftover fixed-height crossWrap from the old tween
        if(box.getParent() instanceof FrameLayout
                &&"crossWrap".equals(((View)box.getParent()).getTag())){
            ViewGroup.LayoutParams wlp=((View)box.getParent()).getLayoutParams();
            if(wlp!=null&&wlp.height!=-2){wlp.height=-2;
                ((View)box.getParent()).setLayoutParams(wlp);}
        }
        refill.run();
        // new rows must be fully opaque in the very next frame
        box.setAlpha(1f);box.setTranslationX(0f);box.setTranslationY(0f);
        resetStagger(box);
        box.requestLayout();box.invalidate();
    }
    // Rows to stagger: grandchildren rows of a grid-like first child
    // (category circles), else the direct children themselves.
    ArrayList<View> staggerTargets(LinearLayout box){
        ArrayList<View> out=new ArrayList<>();
        for(int i=0;i<box.getChildCount();i++){
            View ch=box.getChildAt(i);
            if(ch instanceof LinearLayout&&((LinearLayout)ch).getChildCount()>=2
               &&((LinearLayout)ch).getChildAt(0) instanceof LinearLayout){
                LinearLayout g=(LinearLayout)ch;
                for(int j=0;j<g.getChildCount();j++)out.add(g.getChildAt(j));
            }else out.add(ch);
            if(out.size()>8)break;
        }
        return out;
    }
    void resetStagger(LinearLayout box){
        for(View r:staggerTargets(box)){r.setAlpha(1f);r.setTranslationY(0f);}
    }

    // Dialog action buttons are built INTO the card (not AlertDialog's
    // button bar): styling the stock button bar in onShow changed the
    // dialog height after it was already centred, so the whole popup
    // visibly shifted/translated once. Same reason the window size,
    // background and gravity are all set BEFORE show() below, and the
    // entrance animation has no translation - fade + slight scale only,
    // around the centre, so the popup never moves sideways/up/down.
    // kind: 0=cancel, 1=save, 2/3=delete, 4=导出导入, 5=关闭
    // (each its own tunable capsule group, v14.5)
    Button pillButton(String text,int kind){
        Button b=new Button(this);b.setText(text);
        b.setAllCaps(false);b.setTextSize(15);b.setElevation(0);
        b.setSingleLine(true);b.setEllipsize(null);b.setGravity(Gravity.CENTER);
        b.setStateListAnimator(null);b.setMinWidth(0);b.setMinimumWidth(0);
        b.setMinHeight(0);b.setMinimumHeight(0);
        // v16.7: no pill shadow at all (owner: 阴影太奇怪 - the
        // v16.6 feathered shadow was clipped by the button bounds
        // into a pink rectangular plate). Clean flat capsule, label
        // centred, colour + hairline rim only.
        b.setIncludeFontPadding(false);
        b.setPadding(dp(10),0,dp(10+capReserveR()),dp(capReserveB())); // v17.34
        int g=kind==1?CAP_SAVE:(kind==2||kind==3)?CAP_DELETE
            :kind==4?CAP_SYNC:kind==5?CAP_CLOSE:CAP_CANCEL;
        b.setBackground(capGlass(g,60));
        b.setTextColor(capTextColor(g));
        b.setTypeface(Typeface.DEFAULT_BOLD);
        pressAnim(b);return b;
    }
    LinearLayout pillRow(Button... btns){
        LinearLayout row=new LinearLayout(this);
        for(int i=0;i<btns.length;i++){
            LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(0,dp(52),1f);
            if(i>0)bp.leftMargin=dp(6);
            if(i<btns.length-1)bp.rightMargin=dp(6);
            row.addView(btns[i],bp);
        }
        return row;
    }
    // iOS spring curve (owner 2026-12-26: 点开卡片出现弹窗的动画要
    // 尽可能像苹果系统). Real damped-spring response, like UIKit's
    // spring dampingRatio ~0.82: fast attack, ~1% elastic overshoot,
    // then settle - instead of Android's polynomial OvershootInterpolator
    // whose velocity kinks at the ends. f(0)=0, f(1)=1 exactly, and the
    // overshoot peaks near mid-duration so alpha is effectively 1 early
    // (no long translucent ghosting) while scale keeps settling.
    static class IosSpring implements android.view.animation.Interpolator{
        final float zeta,omega;
        IosSpring(float zeta,float omega){this.zeta=zeta;this.omega=omega;}
        public float getInterpolation(float t){
            if(t<=0f)return 0f;
            if(t>=1f)return 1f;
            double wd=omega*Math.sqrt(1.0-zeta*zeta);
            double v=1.0-Math.exp(-zeta*omega*t)
                *(Math.cos(wd*t)+zeta/Math.sqrt(1.0-zeta*zeta)*Math.sin(wd*t));
            return (float)v;
        }
    }
    // Instantaneous spring velocity (df/dt, t normalised 0..1) by
    // central difference. Capsule deformation is driven by this, like
    // iOS liquid glass: fast travel stretches the capsule along its
    // direction and squeezes it vertically; as it overshoots and
    // settles the velocity dies and the overshoot amount itself
    // compresses it - inertia you can see, not a canned bell curve.
    static float springVel(IosSpring s,float raw){
        float e=0.008f;
        float a=Math.max(0f,raw-e), b=Math.min(1f,raw+e);
        if(b-a<0.0001f)return 0f;
        return (s.getInterpolation(b)-s.getInterpolation(a))/(b-a);
    }
    // Fix window geometry BEFORE the dialog is shown: final width,
    // centred gravity, no stock window animation (it translated too).
    // Every popup is a GlassDialog so closing animates too: it shrinks
    // back toward the spot that opened it (category row, badge, FAB...)
    // and fades, like iOS zooming back into the icon. Outside-tap and
    // back go through cancel(), buttons through dismiss(); both shrink.
    // v15.8: open-dialog stack. A dialog opened over another
    // (分类详情->修改记录, 删除确认 over 详情) gets a deeper dim so
    // the lower card's buttons/text cannot read through around the
    // upper card; the upper body itself is opaque from frame one.
    final ArrayList<GlassDialog> openDialogs=new ArrayList<>();
    void pauseJiggleForDialog(){
        // Rotating rows under a scaling dialog = double text in
        // every transition frame. Freeze the wobble for the zoom,
        // resume it once the dialog has landed / been revealed.
        if(jiggleAnimator!=null){jiggleAnimator.cancel();jiggleAnimator=null;}
    }
    void resumeJiggleIfNeeded(){
        if(jiggleMode&&jiggleScope!=null&&jiggleScope.isAttachedToWindow())
            startJiggleAnimator();
    }
    class GlassDialog extends Dialog{
        float originRawX=0,originRawY=0; boolean hasOrigin=false;
        boolean dismissing=false,forceDismiss=false;
        int fixedHeightDp=0; // >0: window height locked (记一笔)
        boolean hideKeyboardOnDismiss=false;
        boolean bottomAnchored=false; // sheet sits on the bottom edge
        boolean noHardwareLayer=false; // resize-heavy dialogs redraw direct
        boolean flowCardBody=false; // v16.73: body = 流水卡 surface verbatim
        float dimTarget=0.5f;
        ValueAnimator enterAnim=null;
        final ArrayList<Runnable> afterDismiss=new ArrayList<>();
        void dismissThen(Runnable r){if(r!=null)afterDismiss.add(r);dismiss();}
        void runAfterDismiss(){
            if(afterDismiss.isEmpty())return;
            final ArrayList<Runnable> q=new ArrayList<>(afterDismiss);
            afterDismiss.clear();
            // Post on the activity decor (still attached): the dialog
            // decor is detached by now, its post() would never run.
            // 48ms later: refreshAll() rebuilding whole pages in the
            // same frame the window disappears read as close 卡顿.
            MainActivity.this.getWindow().getDecorView().post(()->{
                for(Runnable r:q)r.run();});
        }
        GlassDialog(Context c){super(c);}
        public boolean dispatchTouchEvent(MotionEvent e){
            if(dismissing)return true; // closing: no double-save/confirm
            // Taps inside a dialog are the origin for any nested popup
            // (date/time picker from 记一笔, delete confirm, ...).
            if(e.getActionMasked()==MotionEvent.ACTION_DOWN)recordTouchOrigin(e);
            return super.dispatchTouchEvent(e);
        }
        public void dismiss(){
            if(forceDismiss){super.dismiss();return;}
            animateOut(false);
        }
        public void cancel(){animateOut(true);}
        void animateOut(final boolean asCancel){
            // v16.0: v8.8 close/cancel restored verbatim in spirit -
            // there was NO exit animation at all. Buttons called
            // dlg.dismiss() directly (dex lambda$showGlassDialog$10/11),
            // outside-tap/back cancelled instantly, and the owner
            // confirms that felt丝滑 with zero卡顿. Every custom exit
            // zoom added since (v10.3+) repainted the whole dialog
            // tree per frame and is what he films as 关闭/取消卡顿.
            if(dismissing)return;
            dismissing=true;
            final View decor=getWindow()!=null?getWindow().getDecorView():null;
            if(decor!=null){
                decor.animate().cancel();
                if(hideKeyboardOnDismiss){
                    try{android.view.inputmethod.InputMethodManager imm=
                        (android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                        if(imm!=null)imm.hideSoftInputFromWindow(decor.getWindowToken(),0);
                    }catch(Exception e){}
                }
            }
            if(enterAnim!=null){enterAnim.cancel();enterAnim=null;}
            openDialogs.remove(this);
            if(asCancel){forceDismiss=true;super.cancel();}
            else super.dismiss();
            dismissing=false;
            resumeJiggleIfNeeded();
            runAfterDismiss();
        }
    }
    void cancelChildAnims(View v){
        v.animate().cancel();
        // v15.3: a half-finished press scale left on a child kept it
        // scaled over neighbours during the dialog zoom = 叠影.
        if(v.getTag()==null||!(v.getTag() instanceof RowMeta)){
            // v15.4: only touch views actually mid-transform. Resetting
            // scale/alpha on EVERY child invalidated the whole dialog
            // tree on the tap frame, so frame one of the close zoom
            // paid a full redraw before it could move.
            if(v.getScaleX()!=1f)v.setScaleX(1f);
            if(v.getScaleY()!=1f)v.setScaleY(1f);
            if(v.getAlpha()!=1f)v.setAlpha(1f);}
        if(v instanceof ViewGroup){
            ViewGroup g=(ViewGroup)v;
            for(int i=0;i<g.getChildCount();i++)cancelChildAnims(g.getChildAt(i));
        }
    }
    void setDialogPivot(View decor,GlassDialog dlg){
        if(decor.getWidth()<=0||decor.getHeight()<=0)return;
        if(dlg.hasOrigin){
            int[] loc=new int[2]; decor.getLocationInWindow(loc);
            decor.setPivotX(Math.max(0f,Math.min(decor.getWidth(),dlg.originRawX-loc[0])));
            decor.setPivotY(Math.max(0f,Math.min(decor.getHeight(),dlg.originRawY-loc[1])));
        }else{
            decor.setPivotX(decor.getWidth()/2f);
            decor.setPivotY(decor.getHeight()/2f);
        }
    }
    void prepDialog(GlassDialog dlg,int widthDp,float dim){
        android.view.Window w=dlg.getWindow(); if(w==null)return;
        // v16.67 (owner: 彩蛋那里也要一样 + 还有选择年月):
        // EVERY dialog body - easter egg and year-month picker
        // included - is the same glassDialog surface, which
        // GlassDrawable.draw routes through the generic
        // LiquidGlass AGSL shader on API 33+ (clear refraction,
        // specular rim, transmitted bottom light, theme-tinted
        // diffuse blobs) with the gradient stack as fallback.
        // The easter egg's old frosted-backdrop snapshot body
        // is gone, so it matches the rest of the UI exactly.
        // v16.73 (owner: 彩蛋窗口边缘细节要和流水卡片一样):
        // flowCardBody dialogs use the record-row surface call
        // verbatim - glass(24).asCard().asRowGrad() - so radius
        // (23dp), rowGrad diffuse stops (ga 0xAA, wm 0.74),
        // tintA, scatter rim stroke and LiquidGlass edgeScale=1
        // are item-for-item the 流水卡 parameters, not the
        // near-opaque glassDialog(34) dialog surface.
        // v17.44: California easter uses near-opaque dialog glass
        // (rowGrad alpha 0xAA let page ¥ amounts read through and
        // washed the edge out) + refined single hairline border.
        GlassDrawable dlgBg=(dlg.flowCardBody&&iosTheme())
            ?glassDialog(24).asCard().asFineCalBorder()
            :dlg.flowCardBody
            ?glass(24).asCard().asRowGrad()
            :glassDialog(34).asCard();
        // v17.33: pixel dialog = one clean square border. The offset
        // shadow slab inside the window bounds read as a second,
        // misaligned frame around the picker window.
        if(pixelTheme())dlgBg.asFlatShadow();
        w.setBackgroundDrawable(dlgBg);
        // Stacked dialog (edit/confirm over detail): deepen the
        // dim so the lower dialog is fully covered visually.
        if(!openDialogs.contains(dlg)){
            if(!openDialogs.isEmpty())dim=Math.max(dim,0.66f);
            openDialogs.add(dlg);
        }
        dlg.dimTarget=dim;
        // Dim starts part-way and rides the same curve as the
        // enter zoom (no unsynced bright frame behind the card).
        w.setDimAmount(dim); // v16.0 v8.8: dim set once, full
        w.setGravity(Gravity.CENTER); // owner: 所有弹窗居中偏上，不要贴底
        w.setWindowAnimations(0);
        int width=Math.min(dp(widthDp),
            getResources().getDisplayMetrics().widthPixels-dp(40));
        // Fixed height (记一笔/修改记录): WRAP_CONTENT re-measured and
        // re-centred the window when the keyboard resized it and when
        // 支出/收入 switched grid height - the visible squeeze/jump.
        int height=dlg.fixedHeightDp>0
            ?Math.min(dp(dlg.fixedHeightDp),
                getResources().getDisplayMetrics().heightPixels-dp(96))
            :WindowManager.LayoutParams.WRAP_CONTENT;
        w.setLayout(width,height);
        WindowManager.LayoutParams at=w.getAttributes();
        at.x=0;at.y=-dp(44);w.setAttributes(at); // centre-upper
        // Grow out of the tapped spot if the tap is fresh; a stale or
        // programmatic open just zooms from the centre.
        if(android.os.SystemClock.uptimeMillis()-lastTouchAt<2500){
            dlg.hasOrigin=true;
            dlg.originRawX=lastTouchRawX; dlg.originRawY=lastTouchRawY;
        }
        View decor=w.getDecorView();
        // v15.7 early state: alpha 0, scale 0.97, hardware layer
        // (unless jiggle rows rotate inside / resize-heavy dialog),
        // so the enter zoom is a GPU texture transform of a light
        // tree, exactly as in v11.5.
        // v15.8 first frame is already the real opaque card,
        // only 1.5% small and 6dp low - never a translucent
        // half-finished frame over the page.
        // v16.0 v8.8 prep state (dex): alpha 0, scale 0.96,
        // translation 0, no forced hardware layer.
        // v16.73: 流水卡 elevation=0 (no cast shadow at rest);
        // match it - no dialog window shadow either.
        if(dlg.flowCardBody||pixelTheme())decor.setElevation(0); // v17.33 no cast shadow past pixel border
        decor.setAlpha(0f);decor.setScaleX(0.96f);decor.setScaleY(0.96f);
        decor.setTranslationX(0f);decor.setTranslationY(0f);
        decor.setLayerType(View.LAYER_TYPE_NONE,null);
    }
    // v15.7: original early enter animation restored verbatim from
    // v11.5 (dex-verified): alpha 0 + scale 0.97 at prep, 260ms
    // IosSpring(0.86,13), scale=0.97+0.03f, alpha=clamp(6f) (fully
    // opaque almost immediately), dim=dimTarget*clamp(1.6f).
    void animateDialogIn(final GlassDialog dlg){
        // v16.0: v8.8 animateDialogIn restored from dex verbatim:
        // decor.animate().alpha(1).scaleX(1).scaleY(1)
        // .translationX(0).translationY(0).setDuration(300)
        // .setInterpolator(new PathInterpolator(0.22f,1f,0.36f,1f)).
        // One ViewPropertyAnimator, no per-frame listener, no dim
        // animation, no hardware-layer toggling.
        android.view.Window w=dlg.getWindow(); if(w==null)return;
        final View decor=w.getDecorView();
        pauseJiggleForDialog();
        decor.animate().cancel();
        decor.animate().alpha(1f).scaleX(1f).scaleY(1f)
            .translationX(0f).translationY(0f)
            .setDuration(300)
            .setInterpolator(new PathInterpolator(0.22f,1f,0.36f,1f))
            .withEndAction(()->resumeJiggleIfNeeded())
            .start();
    }
    void showPrepared(GlassDialog dlg,int widthDp,float dim){
        prepDialog(dlg,widthDp,dim);
        dlg.setOnShowListener(d->animateDialogIn(dlg));
        dlg.show();
    }

    // Easter egg popup: same liquid-glass GlassDialog as every other
    // popup, so it grows out of the title with the iOS spring enter
    // animation and shrinks back smoothly on outside-tap / back
    // (cancel() path). Centred-upper via prepDialog, like the rest.
    void showEasterEgg(){
        LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.setPadding(dp(28),dp(30),dp(28),dp(28));
        // Full app icon (dark-green tile + yellow ring), shown as a
        // rounded app-icon tile like on the home screen - not just
        // the bare yellow ring.
        ImageView icon=new ImageView(this);
        icon.setImageResource(R.drawable.ic_easter); // v17.83 v17.78 source glass ¥, 4x supersampled smooth squircle alpha
        if(icon.getDrawable() instanceof android.graphics.drawable.BitmapDrawable)
            ((android.graphics.drawable.BitmapDrawable)icon.getDrawable()).setMipMap(true); // trilinear downscale, no edge aliasing
        icon.setScaleType(ImageView.ScaleType.FIT_XY);
        final int iconR=dp(18);
        icon.setOutlineProvider(new ViewOutlineProvider(){
            public void getOutline(View v,Outline o){
                o.setRoundRect(0,0,v.getWidth(),v.getHeight(),iconR);}});
        icon.setClipToOutline(false); // alpha already feathered squircle; hard clip would re-alias
        icon.setElevation(0); // v17.78 outline shadow (round-rect) mismatched squircle alpha = coarse edge
        LinearLayout.LayoutParams ilp=new LinearLayout.LayoutParams(dp(78),dp(78));
        ilp.gravity=Gravity.CENTER_HORIZONTAL;
        box.addView(icon,ilp);
        // App name right under the icon (owner 2026-12-26).
        TextView name=tv("淳记账",24,INK,true);
        name.setGravity(Gravity.CENTER);
        name.setPadding(0,dp(12),0,0);box.addView(name);
        // v16.24 (owner 2026-12-26): 文案必须一行 - single line,
        // size fitted by measured text width against the dialog
        // content width so App never wraps to a second line.
        TextView msg=tv("这是Swag-rizz-3301和Muse一起做的记账App",16,darkTheme()?Color.WHITE:0xFF3A3A3C,false); // v17.46 night+pixel easter sentence white
        msg.setGravity(Gravity.CENTER);msg.setSingleLine(true);
        msg.setLineSpacing(0,1.4f);
        int msgAvail=Math.min(dp(320),
            getResources().getDisplayMetrics().widthPixels-dp(40))-dp(64);
        float msgSize=16f;
        while(msgSize>11f&&msg.getPaint().measureText(
                "这是Swag-rizz-3301和Muse一起做的记账App")>msgAvail){
            msgSize-=0.5f;msg.setTextSize(msgSize);}
        msg.setPadding(dp(4),dp(10),dp(4),0);box.addView(msg);
        TextView sub=tv("v17.106 · 每一笔，都算数",12,pixelTheme()?Color.WHITE:SUB,false); // v17.40 pixel easter small text white
        sub.setGravity(Gravity.CENTER);sub.setPadding(0,dp(14),0,0);box.addView(sub);
        GlassDialog dlg=new GlassDialog(this);
        // v16.67: body = generic liquid-glass dialog surface
        // (prepDialog), same as every other popup; no frosted
        // backdrop snapshot any more.
        // 关闭键 (owner 2026-12-26): no more 点空白退出 - the 关闭
        // capsule button is the way out.
        Button close=new Button(this);close.setText("关闭");
        close.setAllCaps(false);close.setTextSize(15);close.setElevation(0);
        close.setSingleLine(true);close.setGravity(Gravity.CENTER);
        close.setStateListAnimator(null);close.setMinWidth(0);
        close.setMinimumWidth(0);close.setMinHeight(0);close.setMinimumHeight(0);
        close.setPadding(dp(4),0,dp(4),0);
        close.setTypeface(Typeface.DEFAULT_BOLD);
        // v16.30 (owner 2026-12-26): back to the v16.21 popup,
        // only the 关闭 button colour changes.
        // v16.32 (owner 2026-12-26): 胶囊颜色渐变不够明显 +
        // 随APP颜色 - obvious theme 主色->撞色 diagonal
        // gradient (deepened so white text stays clear),
        // replacing the flat solid dark-green.
        close.setTextColor(0xFFFFFFFF);
        // easterCloseGlass -> GlassDrawable strongGrad, drawn
        // through the same generic LiquidGlass shader (vivid
        // theme gradient, specular rim), 108x38dp / 15sp below.
        close.setBackground(easterCloseGlass(60));
        pressAnim(close);
        close.setOnClickListener(v->{hapticTick();dlg.dismiss();});
        // v16.31 (owner 2026-12-26): 关闭胶囊做小一点,
        // 字大小不变 (15sp above).
        LinearLayout.LayoutParams clp=new LinearLayout.LayoutParams(dp(108),dp(38));
        clp.gravity=Gravity.CENTER_HORIZONTAL;clp.topMargin=dp(22);
        box.addView(close,clp);
        dlg.setContentView(box);
        dlg.setCanceledOnTouchOutside(false); // 去除点空白退出
        dlg.setCancelable(false); // only the 关闭 capsule exits
        // v16.73 (owner: 彩蛋窗口边缘细节要和流水卡片一样):
        // body surface = glass(24).asCard().asRowGrad(), the
        // record-row call verbatim (23dp radius, ga 0xAA diffuse
        // stops, scatter rim, elevation 0/no shadow); 关闭
        // capsule joins scatter/diffuse in GlassDrawable.draw.
        // No dialog-only edge parameters remain.
        dlg.flowCardBody=true;
        showPrepared(dlg,320,0.32f); // edge = 流水卡, item for item
    }
    // iOS 26 style confirm alert (owner reference): big arc-rounded glass
    // card, bold title top-left, short description under it, then two equal
    // pill buttons at the bottom - light-grey Secondary / solid Primary
    // (red for destructive). No stock square dialog anywhere.
    void showIosConfirm(String title,String msg,String confirm,boolean destructive,Runnable onConfirm){
        showIosConfirm(title,msg,confirm,destructive,onConfirm,null);
    }
    void showIosConfirm(String title,String msg,String confirm,boolean destructive,Runnable onConfirm,Runnable onCancel){
        LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(24),dp(22),dp(24),dp(20));
        box.addView(tv(title,18,INK,true));
        TextView m=tv(msg,15,0xFF3A3A3C,false);
        m.setLineSpacing(0,1.25f);m.setPadding(0,dp(8),0,dp(20));box.addView(m);
        LinearLayout row=new LinearLayout(this);
        Button cancel=new Button(this);cancel.setText("取消");
        Button ok=new Button(this);ok.setText(confirm);
        for(Button b:new Button[]{cancel,ok}){
            b.setAllCaps(false);b.setTextSize(16);b.setElevation(0);
            // No stock state-list animator and no shadow at all
            // (v16.7): clean flat capsule, elevation stays 0.
            b.setStateListAnimator(null);
            b.setMinWidth(0);b.setMinimumWidth(0);
            b.setMinHeight(0);b.setMinimumHeight(0);
            b.setIncludeFontPadding(false);b.setPadding(dp(10),0,dp(10+capReserveR()),dp(capReserveB())); // v17.34
            b.setGravity(Gravity.CENTER);
            b.setTypeface(Typeface.DEFAULT_BOLD);pressAnim(b);}
        cancel.setBackground(capGlass(CAP_CANCEL,60));
        cancel.setTextColor(capTextColor(CAP_CANCEL));
        int okGroup=destructive?CAP_DELETE:CAP_SAVE;
        ok.setBackground(capTint(okGroup,60));
        ok.setTextColor(capTextColor(okGroup));
        LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,dp(52),1f);
        cp.rightMargin=dp(6);row.addView(cancel,cp);
        LinearLayout.LayoutParams op=new LinearLayout.LayoutParams(0,dp(52),1f);
        op.leftMargin=dp(6);row.addView(ok,op);
        box.addView(row);
        GlassDialog dlg=new GlassDialog(this); dlg.setContentView(box);
        cancel.setOnClickListener(v->dlg.dismissThen(onCancel));
        // Tapping outside / back counts as cancel too.
        dlg.setOnCancelListener(d->{if(onCancel!=null)onCancel.run();});
        ok.setOnClickListener(v->{if(destructive)hapticDelete();else hapticConfirm();dlg.dismissThen(onConfirm);});
        showPrepared(dlg,340,0.45f);
    }
    // ---------- Custom glass date / time pickers ----------
    // Owner: the stock Android DatePicker/TimePicker dialogs look ancient
    // (teal header, square corners). These replacements use the same liquid
    // glass as the rest of the app: gradient glass body, big arc-rounded
    // corners everywhere (no right angles), pill buttons, squircle day
    // cells like the expense calendar, and iOS-style scroll wheels for time.
    void showGlassDialog(LinearLayout box,Runnable onConfirm){
        Button cancel=pillButton("取消",0),ok=pillButton("确定",1);
        if(pixelTheme()&&capColorStored[CAP_SAVE]==0){
            // v17.32: neon-green 确定 dominated the picker window;
            // arcade blue confirm, green stays as thin accents only.
            ok.setBackground(glassTintDeep(0xFF2D9CDB,60).asCapGroup(CAP_SAVE));
            ok.setTextColor(Color.WHITE);
        }
        if(pixelTheme()){ // v17.33 single square border, no offset slab
            ((GlassDrawable)cancel.getBackground()).asFlatShadow();
            ((GlassDrawable)ok.getBackground()).asFlatShadow();}
        LinearLayout row=pillRow(cancel,ok);
        LinearLayout.LayoutParams rp=lp(-1,-2);rp.topMargin=dp(16);rp.bottomMargin=dp(14);
        box.addView(row,rp);
        GlassDialog dlg=new GlassDialog(this); dlg.setContentView(box);
        // Picker content animates continuously (wheel/header): a
        // hardware layer over the translucent glass body re-rasters
        // without fully clearing, accumulating moving-text ghosts
        // (v12.6 owner video: 标题数字/滚轮重影). Draw direct.
        dlg.noHardwareLayer=true;
        cancel.setOnClickListener(v->dlg.dismiss());
        ok.setOnClickListener(v->{hapticTick();dlg.dismissThen(onConfirm);});
        showPrepared(dlg,360,0.5f);
    }
    LinearLayout pickerBox(String title){
        LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(22),dp(20),dp(22),dp(6));
        TextView t=tv(title,13,SUB,true);box.addView(t);
        return box;
    }
    TextView pickerHeader(LinearLayout box){
        // v17.48: framework autosize did not shrink before first
        // layout (周一 clipped to 周-). Measure manually in
        // onMeasure and shrink 30->18sp to fit available width.
        TextView h=new TextView(this){
            protected void onMeasure(int wSpec,int hSpec){
                int avail=MeasureSpec.getSize(wSpec)-getPaddingLeft()-getPaddingRight();
                CharSequence txt=getText();
                if(avail>0&&txt!=null&&txt.length()>0){
                    float sd=getResources().getDisplayMetrics().scaledDensity;
                    android.graphics.Paint p=new android.graphics.Paint(getPaint());
                    p.setTextSize(30f*sd);
                    float tw=p.measureText(txt.toString());
                    float sp=tw>avail?Math.max(18f,30f*avail/tw*0.98f):30f;
                    float cur=getTextSize()/sd;
                    if(Math.abs(cur-sp)>0.1f) setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP,sp);
                }
                super.onMeasure(wSpec,hSpec);
            }
        };
        h.setTextSize(30);h.setTextColor(INK);
        h.setTypeface(Typeface.create("sans-serif-medium",Typeface.BOLD));
        h.setPadding(0,dp(4),0,dp(14));
        h.setSingleLine(true);h.setEllipsize(null);h.setIncludeFontPadding(false);
        box.addView(h,new LinearLayout.LayoutParams(-1,-2));return h;
    }
    void showGlassDatePicker(int y,int mo,int d,String title,java.util.function.Consumer<int[]> cb){
        final int[] sel={y,mo,d};
        final Calendar view=Calendar.getInstance();view.set(y,mo,1);
        LinearLayout box=pickerBox(title);
        final TextView header=pickerHeader(box);
        final String[] wk={"周日","周一","周二","周三","周四","周五","周六"};
        final Runnable paintHeader=()->{
            Calendar c=Calendar.getInstance();c.set(sel[0],sel[1],sel[2]);
            header.setText(sel[0]+"年"+(sel[1]+1)+"月"+sel[2]+"日 "+wk[c.get(Calendar.DAY_OF_WEEK)-1]);
        };
        paintHeader.run();
        // month navigation: round glass arrows + centred month label
        LinearLayout nav=new LinearLayout(this);nav.setGravity(Gravity.CENTER_VERTICAL);
        final TextView monthTv=tv("",16,INK,true);monthTv.setGravity(Gravity.CENTER);
        Button prev=new Button(this),next=new Button(this);
        for(Button b:new Button[]{prev,next}){
            b.setTextSize(18);b.setTextColor(capColorStored[CAP_UNSEL]!=0?capTextColor(CAP_UNSEL):accent());b.setBackground(capGlass(CAP_UNSEL,60));
            b.setElevation(0);b.setStateListAnimator(null);
            b.setMinWidth(0);b.setMinimumWidth(0);b.setMinHeight(0);b.setMinimumHeight(0);
            b.setPadding(0,0,0,dp(2));pressAnim(b);}
        prev.setText("‹");next.setText("›");
        nav.addView(prev,new LinearLayout.LayoutParams(dp(42),dp(42)));
        nav.addView(monthTv,new LinearLayout.LayoutParams(0,-2,1));
        nav.addView(next,new LinearLayout.LayoutParams(dp(42),dp(42)));
        box.addView(nav);
        LinearLayout wkRow=new LinearLayout(this);wkRow.setPadding(0,dp(12),0,dp(4));
        for(String s:new String[]{"日","一","二","三","四","五","六"}){
            TextView t=tv(s,12,SUB,true);t.setGravity(Gravity.CENTER);
            wkRow.addView(t,new LinearLayout.LayoutParams(0,-2,1));}
        box.addView(wkRow);
        final LinearLayout grid=new LinearLayout(this);grid.setOrientation(LinearLayout.VERTICAL);
        box.addView(grid);
        final Runnable[] paintGrid=new Runnable[1];
        final int[] animDir={0};
        paintGrid[0]=()->{
            monthTv.setText(view.get(Calendar.YEAR)+"年"+(view.get(Calendar.MONTH)+1)+"月");
            grid.removeAllViews();
            Calendar first=(Calendar)view.clone();first.set(Calendar.DAY_OF_MONTH,1);
            int lead=first.get(Calendar.DAY_OF_WEEK)-1;
            int days=view.getActualMaximum(Calendar.DAY_OF_MONTH);
            Calendar today=Calendar.getInstance();
            LinearLayout row=null;
            for(int i=0;i<lead+days;i++){
                if(i%7==0){row=new LinearLayout(this);
                    LinearLayout.LayoutParams rp=lp(-1,-2);rp.bottomMargin=dp(4);grid.addView(row,rp);}
                FrameLayout slot=new FrameLayout(this);
                if(i>=lead){
                    final int day=i-lead+1;
                    boolean isSel=sel[0]==view.get(Calendar.YEAR)&&sel[1]==view.get(Calendar.MONTH)&&sel[2]==day;
                    boolean isToday=today.get(Calendar.YEAR)==view.get(Calendar.YEAR)
                        &&today.get(Calendar.MONTH)==view.get(Calendar.MONTH)
                        &&today.get(Calendar.DAY_OF_MONTH)==day;
                    int dow=(i%7);
                    TextView cell=tv(""+day,15,isSel?capTextColor(CAP_DATE):(isToday?capColor(CAP_DATE):(dow==0||dow==6?SUB:INK)),isSel||isToday);
                    cell.setGravity(Gravity.CENTER);
                    // squircle glass cell with a bigger corner arc
                    // (owner: 边角弧度大一点), never a circle/square
                    cell.setBackground(isSel?capTint(CAP_DATE,4):glassSoft(4));
                    cell.setElevation(0);pressAnim(cell);
                    cell.setOnClickListener(v->{
                        sel[0]=view.get(Calendar.YEAR);sel[1]=view.get(Calendar.MONTH);sel[2]=day;
                        paintHeader.run();animDir[0]=0;paintGrid[0].run();});
                    FrameLayout.LayoutParams cp=new FrameLayout.LayoutParams(dp(40),dp(40));
                    cp.gravity=Gravity.CENTER;slot.addView(cell,cp);
                }
                row.addView(slot,new LinearLayout.LayoutParams(0,dp(44),1));
            }
            if(row!=null)while(row.getChildCount()<7)
                row.addView(new View(this),new LinearLayout.LayoutParams(0,dp(44),1));
            // v15.3: month paging swaps instantly - the 16dp slide
            // translated the whole translucent grid over the dialog.
            grid.animate().cancel();grid.setAlpha(1f);
            grid.setTranslationX(0f);grid.setTranslationY(0f);
        };
        paintGrid[0].run();
        prev.setOnClickListener(v->{view.add(Calendar.MONTH,-1);animDir[0]=-1;paintGrid[0].run();});
        next.setOnClickListener(v->{view.add(Calendar.MONTH,1);animDir[0]=1;paintGrid[0].run();});
        // v16.70 (owner: 回到今天没做好): near-opaque liquid pill
        // (was capGlass CAP_INPUT at ~55% alpha - washed out, ghost
        // text behind showed through, edge looked rough). Deeper
        // accent text, 14sp, taller capsule, centred.
        TextView todayBtn=tv("回到今天",14,capColorStored[CAP_INPUT]!=0?capTextColor(CAP_INPUT):mixC(accent(),0xFF000000,0.28f),true);todayBtn.setGravity(Gravity.CENTER);
        todayBtn.setBackground(capColorStored[CAP_INPUT]!=0?capGlass(CAP_INPUT,60):glassPillOpaque(60));
        todayBtn.setElevation(0);
        todayBtn.setIncludeFontPadding(false);todayBtn.setPadding(dp(26),0,dp(26+capReserveR()),dp(capReserveB()));pressAnim(todayBtn); // v17.34
        todayBtn.setOnClickListener(v->{
            Calendar t=Calendar.getInstance();
            sel[0]=t.get(Calendar.YEAR);sel[1]=t.get(Calendar.MONTH);sel[2]=t.get(Calendar.DAY_OF_MONTH);
            view.set(sel[0],sel[1],1);paintHeader.run();animDir[0]=0;paintGrid[0].run();});
        LinearLayout todayRow=new LinearLayout(this);todayRow.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams tp=lp(-2,dp(42));tp.topMargin=dp(12);tp.bottomMargin=dp(4);
        todayRow.addView(todayBtn,tp);
        box.addView(todayRow);
        showGlassDialog(box,()->cb.accept(new int[]{sel[0],sel[1],sel[2]}));
    }
// iOS liquid-glass picker wheel (owner 2026-12-26: 选择年月效果要像
    // 苹果液态玻璃一样丝滑). The old ScrollView wheel repainted items
    // discretely on index change (alpha/scale pops = the 重影 in his
    // video) and snapped with smoothScrollTo. This is a self-drawn
    // physical wheel: continuous offset, 1:1 finger tracking with
    // rubber-banding at the ends, exponential-friction inertia on
    // release, then an under-damped spring吸附 to the nearest item.
    // Items ride a cylinder: projected spacing compresses toward the
    // edges, text foreshortens (scaleY), fades and shrinks smoothly
    // with distance, and the centre item is magnified through the
    // liquid-glass capsule band (translucent fill, white rim stroke,
    // top specular sheen) which bulges slightly with scroll velocity.
    // Everything is drawn in one onDraw with cached paints/gradients -
    // no child views, no per-frame allocation, no ghosting.
    class WheelView extends View{
        final String[] labels; final int[] state; final int stateIdx;
        final Runnable onChange;
        final float itemH=dp(46);
        float offset, vel=0f; // offset in items, vel in items/sec
        float target; boolean animating=false, touching=false;
        long lastFrame=0, lastTickAt=0;
        float downY=0,lastY=0,downOffset=0; long downAt=0; boolean moved=false;
        android.view.VelocityTracker tracker=null;
        final Paint textP=new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint bandP=new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint rimP=new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint sheenP=new Paint(Paint.ANTI_ALIAS_FLAG);
        final RectF bandRect=new RectF();
        Shader bandSh=null,rimSh=null,sheenSh=null; int shW=0,shH=0,bandAccent=0; float bandTrans=-1f;
        WheelView(String[] labels,int initial,int[] state,int stateIdx,Runnable onChange){
            super(MainActivity.this);
            this.labels=labels;this.state=state;this.stateIdx=stateIdx;
            this.onChange=onChange;
            state[stateIdx]=Math.max(0,Math.min(labels.length-1,initial));
            offset=target=state[stateIdx];
            textP.setTextAlign(Paint.Align.CENTER);
            rimP.setStyle(Paint.Style.STROKE);
            rimP.setStrokeWidth(Math.max(1f,dp(1)));
            setContentDescription(labels[state[stateIdx]]);
        }
        protected void onMeasure(int wSpec,int hSpec){
            int w=MeasureSpec.getSize(wSpec);
            if(MeasureSpec.getMode(wSpec)==MeasureSpec.UNSPECIFIED)w=dp(120);
            setMeasuredDimension(w,(int)(itemH*5));
        }
        float clampOffset(float o){return Math.max(0f,Math.min(labels.length-1,o));}
        void syncState(boolean tick){
            int idx=Math.round(clampOffset(offset));
            if(idx!=state[stateIdx]){
                state[stateIdx]=idx;
                setContentDescription(labels[idx]);
                // v16.92: tick FIRST, the instant the item boundary
                // is crossed - no 45ms gate (that read as延迟), and
                // before onChange repaint work.
                // v16.93: playWheelTick itself pulses the haptic in
                // the same call/frame/gate - no separate haptic here
                // (that was a second, differently-gated pulse).
                if(tick)playWheelTick();
                if(onChange!=null)onChange.run();
            }
        }
        final Runnable frame=new Runnable(){public void run(){
            if(!animating)return;
            long now=android.os.SystemClock.uptimeMillis();
            float dt=Math.min(0.032f,Math.max(0.001f,(now-lastFrame)/1000f));
            lastFrame=now;
            // Spring吸附 with the release velocity carried in: stiff
            // enough to feel magnetic, zeta<1 so it overshoots a hair
            // and settles like iOS instead of stopping dead.
            float k=170f, c=2f*0.88f*(float)Math.sqrt(k);
            int steps=3; float sdt=dt/steps;
            for(int i=0;i<steps;i++){
                vel+=(k*(target-offset)-c*vel)*sdt;
                offset+=vel*sdt;
            }
            // Soft walls: never fly past the ends.
            if(offset<-0.45f){offset=-0.45f;vel=Math.max(vel,0f);}
            if(offset>labels.length-0.55f){offset=labels.length-0.55f;vel=Math.min(vel,0f);}
            syncState(true);
            if(Math.abs(target-offset)<0.0015f&&Math.abs(vel)<0.02f){
                offset=target;vel=0f;animating=false;syncState(false);
                invalidate();return;
            }
            invalidate();
            postOnAnimation(this);
        }};
        void startAnim(float to,float v){
            target=clampOffset(to);vel=v;
            if(!animating){animating=true;lastFrame=android.os.SystemClock.uptimeMillis();
                postOnAnimation(frame);}
        }
        void stopAnim(){animating=false;vel=0f;}
        public boolean onTouchEvent(MotionEvent e){
            int a=e.getActionMasked();
            if(a==MotionEvent.ACTION_DOWN){
                stopAnim();touching=true;moved=false;
                downY=lastY=e.getY();downOffset=offset;
                downAt=android.os.SystemClock.uptimeMillis();
                if(tracker!=null)tracker.recycle();
                tracker=android.view.VelocityTracker.obtain();
                tracker.addMovement(e);
                if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(true);
                return true;
            }
            if(tracker!=null)tracker.addMovement(e);
            if(a==MotionEvent.ACTION_MOVE){
                float dy=e.getY()-lastY;lastY=e.getY();
                if(Math.abs(e.getY()-downY)>dp(4))moved=true;
                float delta=-dy/itemH;
                // Rubber band past either end (iOS resistance).
                if(offset<0||offset>labels.length-1)delta*=0.35f;
                offset+=delta;
                offset=Math.max(-0.6f,Math.min(labels.length-0.4f,offset));
                vel=0f;syncState(true);invalidate();
                return true;
            }
            if(a==MotionEvent.ACTION_UP||a==MotionEvent.ACTION_CANCEL){
                touching=false;
                float vy=0f;
                if(tracker!=null){tracker.computeCurrentVelocity(1000);
                    vy=tracker.getYVelocity();tracker.recycle();tracker=null;}
                if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(false);
                long held=android.os.SystemClock.uptimeMillis()-downAt;
                if(a==MotionEvent.ACTION_UP&&!moved&&held<350){
                    // Tap a row: roll it to the centre.
                    float row=(e.getY()-getHeight()/2f)/itemH;
                    int to=Math.round(clampOffset(offset)+row);
                    performClick();
                    startAnim(to,0f);
                }else{
                    // Inertia: exponential friction predicts the resting
                    // point, spring吸附 carries the flick velocity in.
                    float v=-vy/itemH; // items/sec, finger-up = forward
                    v=Math.max(-14f,Math.min(14f,v));
                    float resting=offset+v*0.30f;
                    startAnim(Math.round(clampOffset(resting)),v);
                }
                return true;
            }
            return super.onTouchEvent(e);
        }
        public boolean performClick(){super.performClick();return true;}
        protected void onDetachedFromWindow(){
            stopAnim();
            if(tracker!=null){tracker.recycle();tracker=null;}
            super.onDetachedFromWindow();
        }
        protected void onDraw(Canvas c){
            float w=getWidth(),h=getHeight(),cx=w/2f,cy=h/2f;
            // Liquid-glass centre capsule: translucent body, white
            // translucent rim, top specular sheen; bulges a touch
            // vertically with scroll speed, like liquid being dragged.
            float bulge=Math.min(dp(5),Math.abs(vel)*dp(1.1f)
                +(touching?dp(1):0));
            float inset=dp(6)-Math.min(dp(2),Math.abs(vel)*dp(0.4f));
            bandRect.set(inset,cy-itemH/2f-bulge/2f,w-inset,cy+itemH/2f+bulge/2f);
            // v17.32: pixel wheel band was accent neon-green mixed
            // toward dark = olive capsule. Arcade blue band instead
            // (unless the owner tuned the wheel colour himself).
            int wheelCol=(pixelTheme()&&capColorStored[CAP_WHEEL]==0)?0xFF2D9CDB:capColor(CAP_WHEEL);
            if(bandSh==null||shW!=getWidth()||shH!=getHeight()||bandAccent!=wheelCol||bandTrans!=capTrans(CAP_WHEEL)){
                shW=getWidth();shH=getHeight();bandAccent=wheelCol;bandTrans=capTrans(CAP_WHEEL);
                float bof=capsuleOpacityFor(CAP_WHEEL);
                // tuned 滚轮中心胶囊 tints stronger so the colour reads
                boolean tuned=capColorStored[CAP_WHEEL]!=0;
                int bandCol=bandAccent;
                bandSh=new LinearGradient(0,cy-itemH/2f,0,cy+itemH/2f,
                    new int[]{scaleAlpha(0xB3FFFFFF,bof),
                        alphaC(mixC(bandCol,darkTheme()?0xFF10141F:0xFFFFFFFF,darkTheme()?0.45f:(tuned?0.45f:0.70f)),(int)((tuned?0xD9:0xBD)*bof)),
                        alphaC(mixC(bandCol,darkTheme()?0xFF10141F:0xFFFFFFFF,darkTheme()?0.55f:(tuned?0.35f:0.62f)),(int)((tuned?0xC7:0xA6)*bof)),
                        scaleAlpha(0x99FFFFFF,bof)},
                    new float[]{0f,0.45f,0.8f,1f},Shader.TileMode.CLAMP);
                rimSh=new LinearGradient(0,cy-itemH/2f,w,cy+itemH/2f,
                    new int[]{0xB3FFFFFF,0x73FFFFFF,0x59FFFFFF,0x8CFFFFFF},
                    new float[]{0f,0.35f,0.75f,1f},Shader.TileMode.CLAMP);
                sheenSh=new LinearGradient(0,cy-itemH/2f,0,cy,
                    new int[]{0x59FFFFFF,0x00FFFFFF},null,Shader.TileMode.CLAMP);
            }
            // v17.33 (owner: 选择年月胶囊做成像素风格): pixel theme
            // centre band is a stepped square tile (4dp corners, like
            // every pixel card), not an oval pill.
            float rad=pixelTheme()?dp(4):bandRect.height()/2f;
            // v16.66/67: wheel centre capsule = liquid glass
            // lens (选择年月/时间共用); v16.67 tint deepened
            // (mix-white .88->.70, tintA .60->.74) so the
            // refraction/specular read clearly like the theme
            // pills instead of a flat pale band. Dark centre
            // text stays readable on the light theme tint.
            boolean liquid=false;
            if(android.os.Build.VERSION.SDK_INT>=33){
                boolean tuned2=capColorStored[CAP_WHEEL]!=0;
                int bc=(pixelTheme()&&capColorStored[CAP_WHEEL]==0)?0xFF2D9CDB:capColor(CAP_WHEEL);
                try{liquid=LiquidGlass.drawSurface(c,bandP,bandRect,rad,
                    darkTheme()?0xFF2A3448:0xFFFFFFFF,
                    mixC(bc,darkTheme()?0xFF10141F:0xFFFFFFFF,darkTheme()?0.45f:(tuned2?0.45f:0.70f)),
                    mixC(bc,darkTheme()?0xFF10141F:0xFFFFFFFF,darkTheme()?0.55f:(tuned2?0.35f:0.62f)),
                    (tuned2?0.85f:0.74f)*capsuleOpacityFor(CAP_WHEEL),
                    false,false,1f,
                    pixelTheme()?0xFF16213F:tintC(0.93f),pixelTheme()?0xFF101A3A:tintC(0.84f),
                    pixelTheme()?0xFF2456A6:accent(),pixelTheme()?0xFF5B3FA8:clash(),dp(1));}
                catch(Throwable t){liquid=false;}
                bandP.setColor(0xFFFFFFFF);bandP.setShader(null);
            }
            if(!liquid){
            bandP.setShader(bandSh);
            c.drawRoundRect(bandRect,rad,rad,bandP);
            bandP.setShader(null);
            sheenP.setShader(sheenSh);
            c.drawRoundRect(bandRect,rad,rad,sheenP);
            }
            if(pixelTheme()){
                // crisp pixel frame: green outer line + dark inner line
                rimP.setShader(null);rimP.setStrokeWidth(dp(1.6f));
                rimP.setColor(0xFF2F9E7E);
                float ri=rimP.getStrokeWidth()/2f;
                c.drawRoundRect(new RectF(bandRect.left+ri,bandRect.top+ri,
                    bandRect.right-ri,bandRect.bottom-ri),rad,rad,rimP);
                rimP.setStrokeWidth(dp(1));rimP.setColor(0x6607101F);
                float r2=dp(3);
                c.drawRoundRect(new RectF(bandRect.left+r2,bandRect.top+r2,
                    bandRect.right-r2,bandRect.bottom-r2),Math.max(0,rad-r2),Math.max(0,rad-r2),rimP);
            }else{
                rimP.setShader(rimSh);
                c.drawRoundRect(bandRect,rad,rad,rimP);
            }
            // Cylinder items around the continuous offset.
            int centre=Math.round(offset);
            for(int i=Math.max(0,centre-3);i<=Math.min(labels.length-1,centre+3);i++){
                float d=i-offset, ad=Math.abs(d);
                if(ad>2.75f)continue;
                // Projected Y compresses toward the drum edges.
                float yOff=itemH*(float)(Math.sin(d*0.45)/Math.sin(0.45));
                float foreshorten=(float)Math.cos(Math.min(ad,2.6f)*0.38);
                float mag=1f+0.17f*(float)Math.exp(-d*d*1.7f); // centre lens
                float size=dp(20)*mag*(0.80f+0.20f*foreshorten);
                float alpha=Math.max(0.10f,Math.min(1f,1f-ad*0.36f));
                int col=blendCol(INK,SUB,Math.min(1f,ad));
                textP.setTextSize(size);
                Paint.FontMetrics fm=textP.getFontMetrics();
                float ty=cy+yOff-(fm.ascent+fm.descent)/2f;
                int save=c.save();
                c.translate(cx,cy+yOff);
                c.scale(1f,0.45f+0.55f*foreshorten);
                c.translate(-cx,-(cy+yOff));
                // ONE draw per label (v12.6, owner: 年/月字重影): the
                // old regular+bold overlay double-drew the same text
                // with different glyph widths, so 年/月 showed a
                // permanent double image near the centre. Weight now
                // reads from size/colour morph only, single pass.
                textP.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
                textP.setColor(col);
                textP.setAlpha((int)(255*alpha));
                c.drawText(labels[i],cx,ty,textP);
                c.restoreToCount(save);
            }
            textP.setAlpha(255);
        }
    }
    View makeWheel(String[] labels,int initial,int[] state,int stateIdx,Runnable onChange){
        ensureTickPool(); // v16.92: loaded long before first scroll
        return new WheelView(labels,initial,state,stateIdx,onChange);
    }
    void showGlassTimePicker(int hh,int mm,java.util.function.Consumer<int[]> cb){
        final int[] state={hh,mm};
        LinearLayout box=pickerBox("选择时间");
        final TextView header=tv(String.format(Locale.CHINA,"%02d:%02d",hh,mm),44,INK,true);
        header.setGravity(Gravity.CENTER);header.setPadding(0,dp(6),0,dp(10));box.addView(header);
        final Runnable paintHeader=()->
            header.setText(String.format(Locale.CHINA,"%02d:%02d",state[0],state[1]));
        String[] hours=new String[24],mins=new String[60];
        for(int i=0;i<24;i++)hours[i]=String.format(Locale.CHINA,"%02d",i);
        for(int i=0;i<60;i++)mins[i]=String.format(Locale.CHINA,"%02d",i);
        LinearLayout wheels=new LinearLayout(this);wheels.setGravity(Gravity.CENTER_VERTICAL);
        GlassDrawable trayBg=glassSoft(24).asCard();if(pixelTheme())trayBg.asFlatShadow(); // v17.33 clean tray border
        wheels.setBackground(trayBg);wheels.setElevation(0);
        wheels.setPadding(dp(14),dp(8),dp(14),dp(8));
        wheels.addView(makeWheel(hours,hh,state,0,paintHeader),new LinearLayout.LayoutParams(0,-2,1));
        TextView colon=tv(":",26,INK,true);colon.setGravity(Gravity.CENTER);
        wheels.addView(colon,new LinearLayout.LayoutParams(dp(22),-2));
        wheels.addView(makeWheel(mins,mm,state,1,paintHeader),new LinearLayout.LayoutParams(0,-2,1));
        box.addView(wheels);
        LinearLayout labels=new LinearLayout(this);labels.setPadding(dp(14),dp(6),dp(14),0);
        TextView hl=tv("时",12,SUB,true);hl.setGravity(Gravity.CENTER);
        TextView ml=tv("分",12,SUB,true);ml.setGravity(Gravity.CENTER);
        labels.addView(hl,new LinearLayout.LayoutParams(0,-2,1));
        labels.addView(new View(this),new LinearLayout.LayoutParams(dp(22),1));
        labels.addView(ml,new LinearLayout.LayoutParams(0,-2,1));
        box.addView(labels);
        showGlassDialog(box,()->cb.accept(new int[]{state[0],state[1]}));
    }
    // Year-month picker for the header label (owner 2026-12-26: 顶上年份
    // 点击可以自己选择). Same glass wheels as the time picker, centred
    // dialog; confirming jumps `month` and refreshes the current page
    // (home summary/category/list or analysis), arrows keep working.
    void showYearMonthPicker(){
        final int curY=month.get(Calendar.YEAR),curM=month.get(Calendar.MONTH);
        final int startY=Math.min(curY,Calendar.getInstance().get(Calendar.YEAR))-10;
        final int years=21;
        String[] yLabels=new String[years],mLabels=new String[12];
        for(int i=0;i<years;i++)yLabels[i]=(startY+i)+"年";
        for(int i=0;i<12;i++)mLabels[i]=(i+1)+"月";
        final int[] state={curY-startY,curM};
        LinearLayout box=pickerBox("选择年月");
        final TextView header=tv(curY+"年"+(curM+1)+"月",34,INK,true);
        header.setGravity(Gravity.CENTER);header.setPadding(0,dp(6),0,dp(10));box.addView(header);
        final Runnable paintHeader=()->
            header.setText((startY+state[0])+"年"+(state[1]+1)+"月");
        LinearLayout wheels=new LinearLayout(this);wheels.setGravity(Gravity.CENTER_VERTICAL);
        // v16.67: wheels tray = glassSoft card -> generic
        // LiquidGlass shader, same as all UI cards; dialog
        // body (prepDialog) and 取消/确定 pillButtons
        // (capGlass -> GlassDrawable) take the same path.
        GlassDrawable trayBg=glassSoft(24).asCard();if(pixelTheme())trayBg.asFlatShadow(); // v17.33 clean tray border
        wheels.setBackground(trayBg);wheels.setElevation(0);
        wheels.setPadding(dp(14),dp(8),dp(14),dp(8));
        wheels.addView(makeWheel(yLabels,state[0],state,0,paintHeader),new LinearLayout.LayoutParams(0,-2,1));
        wheels.addView(makeWheel(mLabels,state[1],state,1,paintHeader),new LinearLayout.LayoutParams(0,-2,1));
        box.addView(wheels);
        showGlassDialog(box,()->{
            month.set(Calendar.DAY_OF_MONTH,1);
            month.set(Calendar.YEAR,startY+state[0]);
            month.set(Calendar.MONTH,state[1]);
            refreshAll();
        });
    }
    // True Gaussian blur via RenderEffect (Android 12+); no-op on older versions.
    void applyBlur(View v,float radius){
        if(android.os.Build.VERSION.SDK_INT<31)return;
        try{
            Class<?> re=Class.forName("android.graphics.RenderEffect");
            Object eff=radius<=0.5f?null:re.getMethod("createBlurEffect",float.class,float.class,Shader.TileMode.class)
                .invoke(null,radius,radius,Shader.TileMode.CLAMP);
            v.getClass().getMethod("setRenderEffect",re).invoke(v,eff);
        }catch(Throwable e){}
    }
    final Runnable fabRestore=()->{fabFaded=false;if(fab!=null)fab.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(260).start();};

    // v16.9 crash fix: v16.8 edge-to-edge (transparent bars +
    // setDecorFitsSystemWindows(false) + insets listener) crashed
    // on open on the owner's phone. Reverted to the safest scheme:
    // NO edge-to-edge runtime code, NO insets listener; the system
    // bars are simply painted the same pale colour the aurora
    // backdrop has at the top/bottom edge, updated on theme change,
    // with dark icons. Everything wrapped so it can never crash
    // startup even if an OEM window call misbehaves.
    void setupSystemBars(){
        try{
            android.view.Window w=getWindow(); if(w==null)return;
            int top=pixelTheme()?0xFF101A3A:(cartoonTheme()?0xFFDFF4FF:(iosTheme()?0xFFFFE9D6:(darkTheme()?0xFF10141F:(clashAccent!=0?mixC(accent(),0xFFFFFFFF,0.88f):hueC(-8,0.06f,1f)))));
            int bottom=pixelTheme()?0xFF0B2A3A:(cartoonTheme()?0xFFE4F7E8:(iosTheme()?0xFFDFF3F0:(darkTheme()?0xFF090C12:(clashAccent!=0?mixC(clash(),0xFFFFFFFF,0.86f):hueC(235,0.09f,0.98f)))));
            w.setStatusBarColor(top);
            w.setNavigationBarColor(bottom);
            View decor=w.getDecorView();
            if(decor!=null)decor.setSystemUiVisibility(darkTheme()?0:
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                |View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        }catch(Throwable e){}
    }
    protected void onCreate(Bundle b){super.onCreate(b);
        ensureTickPool(); // v16.92: preload wheel tick, zero first-tick delay
        db=new SQLiteOpenHelper(this,"jizhang.db",null,4){
            public void onCreate(SQLiteDatabase d){
                d.execSQL("CREATE TABLE records(id INTEGER PRIMARY KEY AUTOINCREMENT,amount REAL,category TEXT,note TEXT,date TEXT,type INTEGER,time TEXT DEFAULT '00:00',account TEXT DEFAULT '现金',tags TEXT DEFAULT '',ledger TEXT DEFAULT '日常账本',sort_order INTEGER DEFAULT 0)");
                d.execSQL("CREATE TABLE recurring(id INTEGER PRIMARY KEY AUTOINCREMENT,amount REAL,category TEXT,note TEXT,day INTEGER,account TEXT DEFAULT '现金',lastYm TEXT DEFAULT '')");
            }
            public void onUpgrade(SQLiteDatabase d,int o,int n){
                try{d.execSQL("ALTER TABLE records ADD COLUMN time TEXT DEFAULT '00:00'");}catch(Exception e){}
                try{d.execSQL("ALTER TABLE records ADD COLUMN account TEXT DEFAULT '现金'");}catch(Exception e){}
                try{d.execSQL("ALTER TABLE records ADD COLUMN tags TEXT DEFAULT ''");}catch(Exception e){}
                try{d.execSQL("ALTER TABLE records ADD COLUMN ledger TEXT DEFAULT '日常账本'");}catch(Exception e){}
                try{d.execSQL("CREATE TABLE IF NOT EXISTS recurring(id INTEGER PRIMARY KEY AUTOINCREMENT,amount REAL,category TEXT,note TEXT,day INTEGER,account TEXT DEFAULT '现金',lastYm TEXT DEFAULT '')");}catch(Exception e){}
            }
        }.getWritableDatabase();
        try{db.execSQL("UPDATE records SET ledger='日常账本'");}catch(Exception e){}
        // Manual same-day order from drag-to-reorder (v9.3).
        try{db.execSQL("ALTER TABLE records ADD COLUMN sort_order INTEGER DEFAULT 0");}catch(Exception e){}
        // Rename legacy income categories to the short display names so
        // old 微信收入/支付宝收入 records merge with new 微信/支付宝 ones.
        try{db.execSQL("UPDATE records SET category='微信' WHERE type=1 AND category='微信收入'");}catch(Exception e){}
        try{db.execSQL("UPDATE records SET category='支付宝' WHERE type=1 AND category='支付宝收入'");}catch(Exception e){}
        // Legacy 其他收入 merges into the new 其他 income category.
        try{db.execSQL("UPDATE records SET category='其他' WHERE type=1 AND category='其他收入'");}catch(Exception e){}
        try{db.execSQL("UPDATE recurring SET category='微信' WHERE category='微信收入'");}catch(Exception e){}
        try{db.execSQL("UPDATE recurring SET category='支付宝' WHERE category='支付宝收入'");}catch(Exception e){}
        getSharedPreferences("jizhang",MODE_PRIVATE).edit().remove("ledger").remove("ledgers").remove("checkins").apply();
        // 界面颜色: load saved choice before any UI is built so the
        // first frame already wears it; empty = never asked.
        final String savedTheme=getSharedPreferences("jizhang",MODE_PRIVATE).getString("ui_theme","");
        girlTheme="girl".equals(savedTheme);
        // v14.7: DIY colour/transparency tuning deleted - capsule
        // transparency is fixed again and any old self-tuned values
        // are cleared; an old 自定义色 migrates to the nearest
        // curated theme so the UI stays theme-driven.
        glassTransparency=0f;
        if(savedTheme.startsWith("theme")){
            try{currentTheme=Integer.parseInt(savedTheme.substring(5));}catch(Exception e){currentTheme=-1;}
            if(currentTheme<0||currentTheme>=THEME_NAMES.length)currentTheme=-1;
            if(currentTheme>=0)applyThemePalette(currentTheme);
        }else if("custom".equals(savedTheme)){
            int old=getSharedPreferences("jizhang",MODE_PRIVATE).getInt("ui_custom",0);
            currentTheme=nearestTheme(old);
            applyThemePalette(currentTheme);
            SharedPreferences.Editor ed=getSharedPreferences("jizhang",MODE_PRIVATE).edit()
                .putString("ui_theme","theme"+currentTheme)
                .putInt("ui_custom",customAccent).remove("ui_glass_transparency");
            for(int i=0;i<CAP_COUNT;i++){ed.remove("ui_cap_trans_"+i);
                if(capColorStored[i]!=0)ed.putInt("ui_cap_color_"+i,capColorStored[i]);
                else ed.remove("ui_cap_color_"+i);}
            ed.apply();
        }else{
            SharedPreferences.Editor ed=getSharedPreferences("jizhang",MODE_PRIVATE).edit()
                .remove("ui_glass_transparency").remove("ui_custom");
            for(int i=0;i<CAP_COUNT;i++){capColorStored[i]=0;capTransStored[i]=-1f;
                ed.remove("ui_cap_color_"+i).remove("ui_cap_trans_"+i);}
            ed.apply();
        }
        FrameLayout root=new FrameLayout(this);
        // v15.9 opaque backing: root and the aurora layer both
        // carry a solid colour under the cached aurora bitmap,
        // so no frame can ever show the previous frame through
        // a transparent root/page container (motion smear).
        root.setBackgroundColor(0xFFF6F1FA);
        AuroraView aurora=new AuroraView(); auroraView=aurora;
        aurora.setBackgroundColor(0xFFF6F1FA);
        root.addView(aurora,new FrameLayout.LayoutParams(-1,-1));
        // soft pre-feathered colour field; no blur layer, no rectangular artifacts
        content=new FrameLayout(this);
        for(int i=0;i<4;i++){
            scrollers[i]=new ScrollView(this); scrollers[i].setFillViewport(true); scrollers[i].setVerticalScrollBarEnabled(false); scrollers[i].setVerticalFadingEdgeEnabled(true); scrollers[i].setFadingEdgeLength(dp(28)); // v17.73 scroll edge effect
            scrollers[i].setOverScrollMode(View.OVER_SCROLL_NEVER); // no stretch-overscroll distortion
            scrollers[i].setClipChildren(true);scrollers[i].setClipToPadding(true);
            pages[i]=new LinearLayout(this); pages[i].setOrientation(LinearLayout.VERTICAL);
            pages[i].setPadding(dp(20),dp(22),dp(20),dp(172)); // clears FAB (160dp) + tab bar at max scroll
            scrollers[i].addView(pages[i]); content.addView(scrollers[i]);
            scrollers[i].setVisibility(i==0?View.VISIBLE:View.GONE);
        }
        for(int i=0;i<4;i++){final ScrollView sv=scrollers[i];
            sv.setOnScrollChangeListener((v,x,y,ox,oy)->{
                // Perf (v10.6): scrolling already redraws the moving
                // content; recursively invalidating every glass card on
                // each scroll event doubled the frame cost (dropped
                // frames + text ghosting). Sheens refresh once, when
                // the scroll settles (glassDecay end).
                glassScrollY=y;
                // v15.9: repaint the opaque aurora bitmap over
                // the scroll damage every frame (one blit), so
                // vacated card areas are cleared by solid
                // backdrop instead of showing the last frame.
                // v16.0: NO aurora invalidate on scroll (v15.9 added
                // a full-screen bitmap blit to every scroll frame).
                // v8.8 scrolled over a static aurora untouched.
                // v15.8: no velocity/decay bookkeeping per scroll
                // event - glass optics no longer depend on scroll
                // position, scrolling only translates content.
                if(fab==null)return;
                // v15.4: owner explicitly wants the ＋ to go
                // translucent while scrolling (v15.3 removed it as a
                // suspected ghost; he corrected: +按钮滚动时要透明).
                // Fade to 0.22 during scroll, restore ~350ms after
                // the last scroll event. Still clickable throughout.
                if(!fabFaded){fabFaded=true;
                    fab.animate().alpha(0.22f).setDuration(180).start();}
                fab.removeCallbacks(fabRestore);
                fab.postDelayed(fabRestore,350);
            });}
        // Tap blank space on 明细/查询 exits jiggle delete mode (iOS-style).
        // Cards and controls consume their own taps; only unhandled taps
        // reach the page itself.
        for(int i:new int[]{0,1,2,3}){
            final int pi=i;
            pages[pi].setOnClickListener(v->{if(jiggleMode)exitJiggle();});
            // v15.3: clip to the page bounds (badge overflow lives in
            // the 20dp page padding, so clipToPadding stays false and
            // the red × is not cut); unclipped pages let scaled rows
            // draw over neighbouring sections while scrolling.
            pages[pi].setClipChildren(true); pages[pi].setClipToPadding(false);
        }
        root.addView(content,new FrameLayout.LayoutParams(-1,-1));
        // FAB
        fab=new FabButton(); fab.setText(""); fab.setTextSize(30); fab.setTextColor(fabPlusColor());
        fab.setContentDescription("记一笔");
        fab.setTypeface(Typeface.DEFAULT_BOLD); fab.setBackground(fabBackground()); fab.setTextColor(fabPlusColor()); fab.setElevation((pixelTheme()||cartoonTheme())?0:dp(6));
        fab.setShadowLayer(0,0,0,0);
        fab.setIncludeFontPadding(false); fab.setPadding(0,0,0,0); fab.setMinWidth(0); fab.setMinHeight(0); fab.setMinimumWidth(0); fab.setMinimumHeight(0); fab.setStateListAnimator(null); fab.setGravity(Gravity.CENTER); // v17.39 no default Button metrics shifting centre
        fab.setOnClickListener(v->{if(themeEditMode&&dragIsAccount){exitThemeEdit();return;}if(jiggleMode)exitJiggle();hapticTick();showAdd(null);}); pressAnim(fab);
        FrameLayout.LayoutParams fl=new FrameLayout.LayoutParams(dp(60),dp(60),Gravity.BOTTOM|Gravity.END);
        fl.bottomMargin=dp(100); fl.rightMargin=dp(20); root.addView(fab,fl);
        // v17.12 four tabs in ONE floating liquid-glass capsule;
        // only the iOS 26 elastic drag/expand animation is kept.
        FrameLayout bar=new FrameLayout(this); tabBar=bar;
        bar.setClipChildren(false);bar.setClipToPadding(false);
        root.setClipChildren(false);root.setClipToPadding(false);
        LinearLayout barRow=new LinearLayout(this);
        barRow.setClipChildren(false);barRow.setClipToPadding(false);
        FrameLayout mainBar=new FrameLayout(this); tabMainBar=mainBar;
        mainBar.setClipChildren(false);mainBar.setClipToPadding(false);
        mainBar.setBackground(tabBarGlass()); mainBar.setElevation((pixelTheme()||cartoonTheme())?0:dp(8)); // v17.39 no double shadow
        tabPill=new LiquidPillView();
        FrameLayout.LayoutParams pillLp=new FrameLayout.LayoutParams(dp(70),dp(52));
        pillLp.leftMargin=dp(2); pillLp.topMargin=dp(3); mainBar.addView(tabPill,pillLp);
        LinearLayout barTabs=new LinearLayout(this); barTabs.setPadding(dp(2),dp(3),dp(2),dp(3)); // v17.43 no cartoon up-shift (shadow reserve gone since v17.39)
        barTabs.setClipChildren(false);barTabs.setClipToPadding(false);
        String[] names={"明细","分析","查询","资产"};
        String[] tabToks={"__line_tablist__","__line_bars__","__line_search__","__line_tabwallet__"};
        for(int i:new int[]{0,1,2,3}){
            final int idx=i;
            LinearLayout cell=new LinearLayout(this);
            cell.setOrientation(LinearLayout.VERTICAL);cell.setGravity(Gravity.CENTER);
            cell.setPadding(0,dp(7),0,dp(6));
            tabIcons[i]=new LineIconView(tabToks[i]);
            LinearLayout.LayoutParams icLp=new LinearLayout.LayoutParams(dp(24),dp(24));
            icLp.gravity=Gravity.CENTER_HORIZONTAL;cell.addView(tabIcons[i],icLp);
            tabTvs[i]=tv(names[i],13,SUB,true); tabTvs[i].setGravity(Gravity.CENTER); tabTvs[i].setIncludeFontPadding(false);
            cell.addView(tabTvs[i],lp(-1,-2));
            cell.setHapticFeedbackEnabled(false); // v17.53 no OS long-press pulse stacking
            cell.setOnTouchListener((v,e)->{tabDragTouch(cell,idx,e);return true;});
            tabCells[i]=cell;
            barTabs.addView(cell,lpw(1));
        }
        mainBar.addView(barTabs,new FrameLayout.LayoutParams(-1,-2));
        barRow.addView(mainBar,new LinearLayout.LayoutParams(0,-2,1f));
        bar.addView(barRow,new FrameLayout.LayoutParams(-1,-2));
        FrameLayout.LayoutParams bl=new FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM);
        bl.leftMargin=dp(16); bl.rightMargin=dp(16); bl.bottomMargin=dp(16); root.addView(bar,bl); // v17.82 restore tab bar (was swallowed by comment)
        setupSystemBars();
        setContentView(root);
        buildQueryPage();
        refreshAll();
        paintTabs();
        // First open only: ask 男生/女生 (saved on choice, never
        // asked again; changeable later in 资产页「界面颜色」).
        if(savedTheme.isEmpty())
            content.postDelayed(()->showThemeChooser(true),350);
    }
    // ---------- 界面颜色 (男生蓝 / 女生粉) ----------
    void applyTheme(){
        setupSystemBars();
        if(auroraView!=null){
            if(auroraView.cache!=null)auroraView.cache.recycle();
            auroraView.cache=null; auroraView.setBackgroundColor(pixelTheme()?0xFF07101F:(cartoonTheme()?0xFFFFF7DC:(darkTheme()?0xFF0B0E15:0xFFF6F1FA))); auroraView.invalidate();}
        if(fab!=null){fab.setBackground(fabBackground());fab.setTextColor(fabPlusColor());fab.setShadowLayer(0,0,0,0);fab.setElevation((pixelTheme()||cartoonTheme())?0:dp(6));}
        if(tabMainBar!=null){tabMainBar.setBackground(tabBarGlass());tabMainBar.setElevation((pixelTheme()||cartoonTheme())?0:dp(8));} if(tabSearchBar!=null)tabSearchBar.setBackground(tabSearchGlass(tab==2));
        if(tabPill!=null)tabPill.invalidate();
        // 查询页 is built once; rebuild it in the new colours. Other
        // pages rebuild on tab switch; current page refreshes now.
        pages[2].removeAllViews(); qText=""; buildQueryPage();
        pageDirty[2]=true;
        refreshAll(); paintTabs();
    }
    // Nearest curated theme for an old DIY colour (by hue; a greyish
    // colour lands on 极简黑白).
    static int nearestTheme(int c){
        if(c==0)return 0;
        float[] hsv=new float[3];Color.colorToHSV(c,hsv);
        if(hsv[1]<0.15f)return 17; // greyish -> 极夜黑 × 瀑布蓝
        int best=0;float bd=1e9f;
        for(int i=0;i<THEME_NAMES.length;i++){
            if(i>=19)continue;
            float[] th=new float[3];Color.colorToHSV(THEME_COLORS[i][0],th);
            float d=Math.abs(hsv[0]-th[0]);d=Math.min(d,360f-d);
            if(d<bd){bd=d;best=i;}}
        return best;}
    // Wear a curated palette: accent + coordinated semantic/light
    // capsule shades; everything else follows accent()/parents.
    // 选中/＋ wear the clash colour; a very pale clash （碧落/牙色/
    // 蒸栗色...) would vanish on the pale segment container, so it
    // is deepened in HSV (same hue, more saturation, less value) -
    // never mixed toward the main colour, which greys complements.
    static int readableClash(int c){
        if(capLuminance(c)<=0.70f)return c;
        float[] hsv=new float[3];Color.colorToHSV(c,hsv);
        if(hsv[1]>0.55f)return c; // vivid pale （青柠绿） already pops
        hsv[1]=Math.min(1f,hsv[1]*1.6f+0.08f);hsv[2]*=0.80f;
        return Color.HSVToColor(hsv);}
    static void applyThemePalette(int idx){
        int[] t=THEME_COLORS[idx];
        INK=idx==21?0xFFF2FFF7:(idx==19?0xFFE8EAF0:(idx==20?0xFF000000:(idx==22?0xFF20242B:0xFF1D1D1F)));
        SUB=idx==21?0xFFA9B8D8:(idx==19?0xFF9AA3B2:(idx==20?0xFF8E8E93:(idx==22?0xFF6B7280:0xFF5F5F66)));
        customAccent=t[0];clashAccent=t[1];girlTheme=false;glassTransparency=0f;
        for(int i=0;i<CAP_COUNT;i++){capColorStored[i]=0;capTransStored[i]=-1f;}
        // 撞色落点: 选中胶囊 (筛选/账户/日期/滚轮 follow it) and
        // the ＋ button wear the clash colour; 底部tab stays 主色
        // so its label stays readable on the pale tab bar.
        capColorStored[CAP_SEL]=readableClash(t[1]);
        capColorStored[CAP_FAB]=readableClash(t[1]);
        capColorStored[CAP_TAB]=t[0];
        capColorStored[CAP_EXPENSE]=t[2];
        capColorStored[CAP_INCOME]=t[3];
        capColorStored[CAP_DELETE]=t[4];
        capColorStored[CAP_CANCEL]=t[5];
        capColorStored[CAP_UNSEL]=t[5];
        capColorStored[CAP_INPUT]=t[5];
        capColorStored[CAP_SYNC]=t[5];}
    void chooseCuratedTheme(int idx,GlassDialog dlg){
        currentTheme=idx;applyThemePalette(idx);
        SharedPreferences.Editor ed=getSharedPreferences("jizhang",MODE_PRIVATE).edit()
            .putString("ui_theme","theme"+idx).putInt("ui_custom",customAccent)
            .remove("ui_glass_transparency");
        for(int i=0;i<CAP_COUNT;i++){ed.remove("ui_cap_trans_"+i);
            if(capColorStored[i]!=0)ed.putInt("ui_cap_color_"+i,capColorStored[i]);
            else ed.remove("ui_cap_color_"+i);}
        ed.apply();hapticConfirm();
        dlg.dismissThen(()->{applyTheme();
            toast("已换成"+THEME_NAMES[idx]+"主题 "+THEME_ICONS[idx].trim());});
    }
    void chooseTheme(boolean girl,GlassDialog dlg){
        girlTheme=girl; customAccent=0; clashAccent=0; currentTheme=-1; glassTransparency=0f;
        INK=0xFF1D1D1F; SUB=0xFF5F5F66;
        // Preset = reset: every capsule group follows the preset again.
        SharedPreferences.Editor ed=getSharedPreferences("jizhang",MODE_PRIVATE).edit()
            .putString("ui_theme",girl?"girl":"boy").remove("ui_custom")
            .remove("ui_glass_transparency");
        for(int i=0;i<CAP_COUNT;i++){capColorStored[i]=0;capTransStored[i]=-1f;
            ed.remove("ui_cap_color_"+i).remove("ui_cap_trans_"+i);}
        ed.apply();
        hapticConfirm();
        // Apply after the shrink finishes so the close animation
        // stays丝滑, then the whole UI changes colour at once.
        dlg.dismissThen(()->{applyTheme();
            toast(girl?"已换成女生粉色界面 🌸":"已换成男生蓝色界面");});
    }
    // v16.61 (owner 2026-12-26): 恢复v16.58渐变玻璃效果(颜色浓度/渐变/大小按那版),仅阴影改贴弧柔影
    // v16.59: 玻璃胶囊阴影矩形修复+玻璃质感加强
    // v16.58: 界面颜色胶囊做液态半透明
    // 玻璃 + 立体感. One drawable for the 男生蓝/女生粉 pills,
    // the 撞色 left/right swatches and the white name chip:
    // translucent colour body (dialog tint shows through, hues
    // stay recognisable), vertical light-to-shade modelling,
    // a soft top specular pool, bottom bounce light, an inner
    // refraction stroke and a bright outer rim, so the pill
    // reads as a thick lens of glass, not a flat sticker.
    // Everything is drawRoundRect + gradients (no clipPath /
    // BlurMaskFilter facets, no white rectangle, no hard
    // highlight line, no rectangular grey shadow. v16.60: the
    // v16.58 elevation shadow was clipped by ScrollView/box
    // ancestors into straight-edged grey slabs on his phone, so
    // elevation is gone; the drawable insets the pill inside its
    // own bounds and self-draws a feathered arc shadow (layered
    // translucent round-rects, tinted, never grey) in that margin,
    // so nothing outside the view bounds is ever needed/clipped.
    // The split boundary melts over ~3% of the width instead
    // of the old hard white divider, liquid-style, while the
    // two named colours still read clearly left vs right.
    // v16.64 iOS 26 Liquid Glass: clear, no grain/fog.
    class ThemeGlassDrawable extends Drawable{
        final int left,right; final boolean split,chip,selected;
        float bgY=0f; // approx top in dialog coords (backdrop slice)
        ThemeGlassDrawable bgY(float y){bgY=y;return this;}
        final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint sp=new Paint(Paint.ANTI_ALIAS_FLAG);
        long shKey=Long.MIN_VALUE;
        Shader baseSh,vertSh,specSh,bounceSh,rimSh,innerSh,bandSh,sheenSh,underSh,edgeSh,causticSh;
        ThemeGlassDrawable(int l,int r,boolean chip,boolean sel){
            left=l;right=r;split=(l!=r);this.chip=chip;selected=sel;
            sp.setStyle(Paint.Style.STROKE);}
        int glassAlpha(int c){
            float lum=(((c>>16)&255)*0.3f+((c>>8)&255)*0.59f+(c&255)*0.11f)/255f;
            // Pale halves stay nearer opaque so 牙色/蒸栗色 do not
            // wash into the dialog; saturated hues go clearer.
            return lum>0.72f?0xF5:(lum>0.45f?0xF0:0xEC);}
        public void draw(Canvas c){
            Rect b=getBounds(); if(b.width()<=0||b.height()<=0)return;
            // v16.60: reserve a margin inside the bounds for the
            // self-drawn arc shadow; the glass pill itself is inset.
            float padX=dp(chip?5:7),padT=dp(chip?3:4),padB=dp(chip?5:8);
            RectF rf=new RectF(b.left+padX,b.top+padT,
                b.right-padX,b.bottom-padB);
            float W=rf.width(),H=rf.height(),rad=H/2f;
            long key=((long)b.width()<<32)^b.height()^(left*31L+right)
                ^(chip?0x11L:0)^(selected?0x22L:0);
            if(key!=shKey){shKey=key;
                if(chip){
                    // White name chip as clear liquid glass: a
                    // whisper of the two theme colours left/right
                    // under milky white, text stays crisp.
                    int cl=alphaC(mixC(left,0xFFFFFFFF,0.82f),0xE6);
                    int cr=alphaC(mixC(right,0xFFFFFFFF,0.82f),0xE6);
                    baseSh=new LinearGradient(rf.left,rf.top,rf.right,rf.bottom,
                        new int[]{alphaC(mixC(cl,0xFFFFFFFF,0.35f),0xEE),cl,cr,
                                  alphaC(mixC(cr,0xFF000000,0.05f),0xE6)},
                        new float[]{0f,0.42f,0.62f,1f},Shader.TileMode.CLAMP);
                }else if(split){
                    int la=glassAlpha(left),ra=glassAlpha(right);
                    int lHi=alphaC(mixC(left,0xFFFFFFFF,0.07f),la);
                    int lLo=alphaC(mixC(left,0xFF000000,0.10f),la);
                    int rHi=alphaC(mixC(right,0xFFFFFFFF,0.07f),ra);
                    int rLo=alphaC(mixC(right,0xFF000000,0.10f),ra);
                    int mid=alphaC(blendCol(left,right,0.5f),
                        (la+ra)/2);
                    baseSh=new LinearGradient(rf.left,0,rf.right,0,
                        new int[]{lHi,alphaC(left,la),lLo,mid,rLo,
                                  alphaC(right,ra),rHi},
                        new float[]{0f,0.30f,0.478f,0.5f,0.522f,0.72f,1f},
                        Shader.TileMode.CLAMP);
                }else{
                    int a=glassAlpha(left);
                    baseSh=new LinearGradient(rf.left,rf.top,rf.right,rf.bottom,
                        new int[]{alphaC(mixC(left,0xFFFFFFFF,0.08f),a),
                                  alphaC(left,a),
                                  alphaC(mixC(left,0xFF000000,0.14f),a)},
                        new float[]{0f,0.48f,1f},Shader.TileMode.CLAMP);
                }
                // Vertical modelling: lit top, clear middle,
                // shaded underside - the thickness cue.
                vertSh=new LinearGradient(0,rf.top,0,rf.bottom,
                    new int[]{chip?0x59FFFFFF:0x33FFFFFF,0x1AFFFFFF,
                              0x00FFFFFF,chip?0x14000000:0x26000000},
                    new float[]{0f,0.34f,0.62f,1f},Shader.TileMode.CLAMP);
                // Specular pool high on the lens, fully feathered.
                specSh=new RadialGradient(rf.left+W*0.30f,rf.top-H*0.18f,
                    Math.max(W*0.52f,H*1.6f),
                    new int[]{chip?0x66FFFFFF:0x40FFFFFF,0x26FFFFFF,0x00FFFFFF},
                    new float[]{0f,0.45f,1f},Shader.TileMode.CLAMP);
                // Bounce light along the bottom edge.
                bounceSh=new RadialGradient(rf.left+W*0.68f,rf.bottom+H*0.30f,
                    Math.max(W*0.46f,H*1.4f),
                    new int[]{0x33FFFFFF,0x00FFFFFF},
                    new float[]{0f,1f},Shader.TileMode.CLAMP);
                // Outer rim: bright top-left, dimmer bottom-right;
                // selected pills get a stronger, whiter rim.
                rimSh=new LinearGradient(rf.left,rf.top,rf.right,rf.bottom,
                    selected
                        ?new int[]{0xFFFFFFFF,0xD9FFFFFF,0x99FFFFFF,0xE6FFFFFF}
                        :new int[]{0xE6FFFFFF,0x8CFFFFFF,0x59FFFFFF,0xB3FFFFFF},
                    new float[]{0f,0.35f,0.75f,1f},Shader.TileMode.CLAMP);
                // Inner refraction edge, opposite falloff.
                innerSh=new LinearGradient(0,rf.top,0,rf.bottom,
                    new int[]{0x80FFFFFF,0x1FFFFFFF,0x00FFFFFF,0x4DFFFFFF},
                    new float[]{0f,0.30f,0.70f,1f},Shader.TileMode.CLAMP);
                // v16.60 glass: bright top highlight band that
                // melts by ~22% height (lens top surface).
                bandSh=new LinearGradient(0,rf.top,0,rf.bottom,
                    new int[]{0x40FFFFFF,0x1AFFFFFF,0x00FFFFFF,0x00FFFFFF},
                    new float[]{0f,0.08f,0.22f,1f},Shader.TileMode.CLAMP);
                // Diagonal sheen sweeping the lens, feathered.
                sheenSh=new LinearGradient(rf.left,rf.top,rf.right,rf.bottom,
                    new int[]{0x00FFFFFF,0x1AFFFFFF,0x00FFFFFF,0x14FFFFFF,0x00FFFFFF},
                    new float[]{0f,0.28f,0.52f,0.78f,1f},Shader.TileMode.CLAMP);
                // Underside thickness shade inside the bottom arc.
                underSh=new LinearGradient(0,rf.top,0,rf.bottom,
                    new int[]{0x00000000,0x00000000,0x14000000,0x26000000},
                    new float[]{0f,0.66f,0.88f,1f},Shader.TileMode.CLAMP);
                // Liquid-glass edge refraction: bright specular
                // rim light along top arc, clear sides, transmitted
                // light pooling along bottom arc.
                edgeSh=new LinearGradient(0,rf.top,0,rf.bottom,
                    new int[]{0xB8FFFFFF,0x40FFFFFF,0x14FFFFFF,0x66FFFFFF},
                    new float[]{0f,0.30f,0.72f,1f},Shader.TileMode.CLAMP);
                // Caustic-like transmitted light low in the lens.
                causticSh=new RadialGradient(rf.left+W*0.62f,rf.bottom+H*0.12f,
                    Math.max(W*0.42f,H*1.25f),
                    new int[]{0x2EFFFFFF,0x12FFFFFF,0x00FFFFFF},
                    new float[]{0f,0.55f,1f},Shader.TileMode.CLAMP);
            }
            p.setStyle(Paint.Style.FILL);
            // v16.60 self-drawn feathered arc shadow inside the
            // reserved margin: layered translucent round-rects
            // expanding outward + dropping down, tinted with the
            // pill colours (never flat grey), alpha falling off
            // so the edge diffuses along the capsule arc. No
            // elevation, nothing drawn outside the bounds, so no
            // ancestor clip can slice it into a rectangle.
            {
                int tint=mixC(blendCol(left,right,0.5f),0xFF101828,0.55f);
                int layers=chip?8:10;
                float maxExp=dp(chip?4:6);
                for(int i=layers;i>=1;i--){
                    float f=i/(float)layers;
                    float exp=maxExp*f;
                    float dy=dp(chip?1.5f:2.5f)*f+dp(0.5f);
                    int a=(int)((chip?8:11)*(1f-f*0.72f));
                    p.setShader(null);p.setColor(alphaC(tint,a));
                    RectF sr=new RectF(rf.left-exp,rf.top-exp*0.55f+dy,
                        rf.right+exp,rf.bottom+exp*0.75f+dy);
                    float srad=(sr.height())/2f;
                    c.drawRoundRect(sr,srad,srad,p);
                }
                // Contact shade hugging the bottom arc.
                p.setColor(alphaC(tint,chip?16:22));
                RectF cr2=new RectF(rf.left-dp(1),rf.top+dp(1),
                    rf.right+dp(1),rf.bottom+dp(2));
                c.drawRoundRect(cr2,cr2.height()/2f,cr2.height()/2f,p);
            }
            // v16.62 ROOT-CAUSE FIX (owner: 颜色一点没变/全洗淡):
            // Paint colour alpha MULTIPLIES shader output in Skia.
            // The shadow loop above leaves p alpha at 16-22 (contact
            // shade), so every shader layer below was drawn at
            // ~22/255 opacity - the vivid v16.58 body became a 9%
            // wash over the pale dialog (grey-green/grey-pink pills
            // in v16.59-v16.61 screenshots). v16.58 had no self-drawn
            // shadow, paint alpha stayed 255, colours were vivid.
            // Reset to opaque white before any shader draw.
            p.setColor(0xFFFFFFFF);
            // v16.65 Liquid Glass (API 33+ AGSL, Kyant port below):
            // real SDF refraction + dispersion of the dialog
            // backdrop through the pill; gradient layers are the
            // pre-33 / shader-failure fallback.
            boolean liquid=false;
            if(android.os.Build.VERSION.SDK_INT>=33){
                try{liquid=LiquidGlass.draw(c,p,rf,rad,left,right,split,chip,selected,bgY,
                    tintC(0.93f),tintC(0.84f),accent(),clash(),dp(1));}
                catch(Throwable t){liquid=false;}
                p.setColor(0xFFFFFFFF);p.setShader(null);
            }
            if(!liquid){
            p.setShader(baseSh);c.drawRoundRect(rf,rad,rad,p);
            p.setColor(0xFFFFFFFF);
            p.setShader(vertSh);c.drawRoundRect(rf,rad,rad,p);
            p.setShader(specSh);c.drawRoundRect(rf,rad,rad,p);
            p.setShader(bandSh);c.drawRoundRect(rf,rad,rad,p);
            p.setShader(sheenSh);c.drawRoundRect(rf,rad,rad,p);
            p.setShader(bounceSh);c.drawRoundRect(rf,rad,rad,p);
            p.setColor(0xFFFFFFFF);p.setShader(causticSh);c.drawRoundRect(rf,rad,rad,p);
            p.setShader(underSh);c.drawRoundRect(rf,rad,rad,p);
            }
            p.setShader(null);sp.setColor(0xFFFFFFFF);
            // v16.70: shader already refracts/speculars the edge;
            // overlay strokes soften so no thick white frame.
            sp.setAlpha(liquid?130:255);
            // Liquid-glass edge refraction inside the arc.
            float feW=Math.max(1.4f,dp(liquid?1.5f:2.2f));
            sp.setStrokeWidth(feW);sp.setShader(edgeSh);
            RectF fe=new RectF(rf.left+feW/2,rf.top+feW/2,
                rf.right-feW/2,rf.bottom-feW/2);
            c.drawRoundRect(fe,Math.max(0f,rad-feW/2),
                Math.max(0f,rad-feW/2),sp);
            sp.setColor(0xFFFFFFFF);
            // Inner refraction stroke just inside the arc.
            float inW=Math.max(1f,dp(1)*1.1f);
            sp.setStrokeWidth(inW);sp.setShader(innerSh);
            RectF in=new RectF(rf.left+inW*1.6f,rf.top+inW*1.6f,
                rf.right-inW*1.6f,rf.bottom-inW*1.6f);
            c.drawRoundRect(in,Math.max(0f,rad-inW*1.6f),
                Math.max(0f,rad-inW*1.6f),sp);
            // Bright outer rim hugging the capsule arc.
            float rimW=Math.max(1f,dp(1)*(selected?1.45f:(liquid?1.0f:1.35f)));
            sp.setStrokeWidth(rimW);sp.setShader(rimSh);
            RectF out=new RectF(rf.left+rimW/2,rf.top+rimW/2,
                rf.right-rimW/2,rf.bottom-rimW/2);
            c.drawRoundRect(out,rad,rad,sp);
            sp.setShader(null);sp.setAlpha(255);
        }
        public void getOutline(Outline o){Rect b=getBounds();
            int px=dp(chip?5:7),pt=dp(chip?3:4),pb=dp(chip?5:8);
            o.setRoundRect(b.left+px,b.top+pt,b.right-px,b.bottom-pb,
                Math.max(0,(b.height()-pt-pb)/2));}
        public void setAlpha(int a){p.setAlpha(a);sp.setAlpha(a);}
        public void setColorFilter(ColorFilter cf){
            p.setColorFilter(cf);sp.setColorFilter(cf);}
        public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    }

    // ============================================================
    // v17.106: re-checked against upstream Kyant0/AndroidLiquidGlass
    // (Backdrop, default branch kmp, commit 28df770f, 2026-12-12)
    // and aligned to its catalog recipes: effect order
    // vibrancy -> blur -> lens, LiquidButton blur(2dp) +
    // lens(12dp,24dp), LiquidBottomTabs blur(8dp) +
    // lens(24dp,24dp), chromaticAberration 1, Default highlight
    // angle 45 / falloff 1, and press-progress InnerShadow
    // (black 0.15, radius 8dp*progress) + Highlight alpha on
    // the enlarged pills. The upstream Compose/KMP library and
    // its real GraphicsLayer backdrop capture are NOT vendored:
    // this app is Java Views with a manual javac/d8 build, and
    // real backdrop sampling was removed in Dec 2026 after
    // scroll flicker/lag, so the sampled content stays the
    // analytic aurora backdrop and blur is closed-form.
    // v16.65 Liquid Glass - AGSL port of Kyant0/AndroidLiquidGlass
    // (Backdrop, https://github.com/Kyant0/AndroidLiquidGlass),
    // Copyright 2025 Kyant, Apache License 2.0. The upstream is a
    // Compose Multiplatform library, so it cannot be vendored into
    // this manual javac/d8 build; its core shader maths is ported
    // here to a View Drawable instead: rounded-rect SDF + gradient
    // (gradSdRoundedRect), hemispherical circleMap refraction
    // profile, inward sampling (upstream Lens negates
    // refractionAmount), 7-tap chromatic dispersion with the
    // upstream 2/7, 1/7, 1/3 weights, vibrancy saturation 1.5
    // colour control, and the DefaultHighlight specular formula
    // pow(abs(dot(grad, lightNormal)), falloff). Changes vs
    // upstream: the sampled "content" is the dialog backdrop
    // (tint gradient + aurora glows, evaluated analytically in
    // dialog coordinates so scrolling needs no bitmap snapshot),
    // and the pill tint/specular are composited in the same pass.
    // API 33+ only (RuntimeShader); older APIs keep the gradient
    // glass above. One shared shader, uniforms set per pill.
    // ============================================================
    static class LiquidGlass{
        static android.graphics.RuntimeShader shader=null;
        static boolean failed=false;
        static final String AGSL=
        "uniform float2 center;\n"+
        "uniform float2 halfSize;\n"+
        "uniform float radius;\n"+
        "uniform float refractionHeight;\n"+
        "uniform float refractionAmount;\n"+
        "uniform float dispersionScale;\n"+
        "uniform float blurRadius;\n"+ // v17.106 upstream blur() stage
        "uniform float depthEffect;\n"+ // v17.106 upstream lens depthEffect
        "uniform float splitFlag;\n"+
        "uniform float paleFlag;\n"+
        "uniform float selectedFlag;\n"+
        "uniform float bgY;\n"+
        "uniform float dp1;\n"+
        "layout(color) uniform half4 leftColor;\n"+
        "layout(color) uniform half4 rightColor;\n"+
        "layout(color) uniform half4 bgTop;\n"+
        "layout(color) uniform half4 bgBottom;\n"+
        "layout(color) uniform half4 glowA;\n"+
        "layout(color) uniform half4 glowB;\n"+
        // --- Kyant RoundedRectGradSDF / RoundedRectSDF (Apache-2.0)
        "float2 gradSdRoundedRect(float2 coord, float2 halfSize, float radius) {\n"+
        "    float2 cornerCoord = abs(coord) - (halfSize - float2(radius));\n"+
        "    if (cornerCoord.x > 0.0 || cornerCoord.y > 0.0) {\n"+
        "        float2 v = max(cornerCoord, 0.0);\n"+
        "        return sign(coord) * (v * inversesqrt(max(dot(v, v), 1e-6)));\n"+
        "    } else {\n"+
        "        float gradX = step(cornerCoord.y, cornerCoord.x);\n"+
        "        return sign(coord) * float2(gradX, 1.0 - gradX);\n"+
        "    }\n"+
        "}\n"+
        "float sdRoundedRect(float2 coord, float2 halfSize, float radius) {\n"+
        "    float2 cornerCoord = abs(coord) - (halfSize - float2(radius));\n"+
        "    float outside = length(max(cornerCoord, 0.0)) - radius;\n"+
        "    float inside = min(max(cornerCoord.x, cornerCoord.y), 0.0);\n"+
        "    return outside + inside;\n"+
        "}\n"+
        "float circleMap(float x) { return 1.0 - sqrt(max(0.0, 1.0 - x * x)); }\n"+
        // Dialog backdrop in dialog coordinates: tint gradient +
        // aurora glows + a whisper of silk banding so the lens
        // bend is visible, as in the iOS reference over colour.
                "half3 vibrancy(half3 c) {\n"+ // upstream colorControls saturation 1.5
        "    half luma = dot(c, half3(0.213, 0.715, 0.072));\n"+
        "    return clamp(mix(half3(luma), c, half(1.5)), half3(0.0), half3(1.0));\n"+
        "}\n"+
        "half3 backdrop(float2 p) {\n"+
        // v17.106: upstream effect chain is vibrancy() then
        // blur(radius) then lens(). The sampled content here is
        // analytic (gradient + gaussian aurora glows + silk
        // banding), so the blur stage is evaluated in closed
        // form instead of with a bitmap snapshot: a gaussian
        // blur widens each glow (r^2 -> r^2 + blur^2) and scales
        // its amplitude by r^2/(r^2+blur^2), leaves the linear
        // gradient unchanged, and attenuates the silk banding
        // by exp(-0.5*(k*blur)^2). Vibrancy (saturation 1.5) is
        // applied to the source colours first, as upstream.
        // No offscreen capture, so scrolling cannot flicker or
        // lag the way the deleted v17.76-86 sampler did.
        "    float t = clamp((p.y + p.x * 0.35) / (1500.0 * dp1), 0.0, 1.0);\n"+
        "    half3 col = mix(vibrancy(bgTop.rgb), vibrancy(bgBottom.rgb), half(t));\n"+
        "    float2 ga = p - float2(60.0 * dp1, 240.0 * dp1);\n"+
        "    float2 gb = p - float2(300.0 * dp1, 900.0 * dp1);\n"+
        "    float ra = 340.0 * dp1; float rb = 420.0 * dp1;\n"+
        "    float b2 = blurRadius * blurRadius;\n"+
        "    float ra2 = ra * ra + b2; float rb2 = rb * rb + b2;\n"+
        "    col += vibrancy(glowA.rgb) * half(0.20 * (ra * ra / ra2) * exp(-dot(ga, ga) / ra2));\n"+
        "    col += vibrancy(glowB.rgb) * half(0.17 * (rb * rb / rb2) * exp(-dot(gb, gb) / rb2));\n"+
        "    float kw = 0.0636 * blurRadius / dp1;\n"+
        "    col += half3(half(0.012 * exp(-0.5 * kw * kw) * sin((p.x + p.y) * 0.045 / dp1)));\n"+
        "    return col;\n"+
        "}\n"+
        "half4 main(float2 coord) {\n"+
        "    float2 cc = coord - center;\n"+
        "    float sd = sdRoundedRect(cc, halfSize, radius);\n"+
        "    float2 grad = gradSdRoundedRect(cc, halfSize, min(radius * 1.5, min(halfSize.x, halfSize.y)));\n"+ // v17.106 upstream gradRadius
        "    float cLen2 = dot(cc, cc);\n"+
        "    if (cLen2 > 1e-6) grad = normalize(grad + depthEffect * cc * inversesqrt(cLen2));\n"+
        "    float d = 0.0;\n"+
        "    if (-sd < refractionHeight) d = circleMap(1.0 + sd / refractionHeight) * refractionAmount;\n"+
        "    float2 delta = d * grad;\n"+
        "    float2 sampleP = coord + delta + float2(0.0, bgY);\n"+
        "    half3 behind;\n"+
        "    float dispI = (cc.x * cc.y) * dispersionScale;\n"+
        "    float2 disp = delta * dispI;\n"+
        
        "    if (dot(disp, disp) < 1e-4) {\n"+
        "        behind = backdrop(sampleP);\n"+
        "    } else {\n"+
        // upstream 7-tap dispersion, weights 2/7, 1/7, 1/3
        "        float2 s1 = disp * (1.0 / 3.0); float2 s2 = disp * (2.0 / 3.0);\n"+
        "        half3 col = half3(0.0);\n"+
        "        half3 red = backdrop(sampleP + disp);\n"+
        "        col.r += red.r * half(2.0 / 7.0);\n"+
        "        half3 orange = backdrop(sampleP + s2);\n"+
        "        col.r += orange.r * half(2.0 / 7.0); col.g += orange.g * half(1.0 / 7.0);\n"+
        "        half3 yellow = backdrop(sampleP + s1);\n"+
        "        col.r += yellow.r * half(2.0 / 7.0); col.g += yellow.g * half(2.0 / 7.0);\n"+
        "        half3 green = backdrop(sampleP);\n"+
        "        col.g += green.g * half(2.0 / 7.0);\n"+
        "        half3 cyan = backdrop(sampleP - s1);\n"+
        "        col.g += cyan.g * half(2.0 / 7.0); col.b += cyan.b * half(1.0 / 3.0);\n"+
        "        half3 blue = backdrop(sampleP - s2);\n"+
        "        col.b += blue.b * half(1.0 / 3.0);\n"+
        "        half3 purple = backdrop(sampleP - disp);\n"+
        "        col.r += purple.r * half(1.0 / 7.0); col.b += purple.b * half(1.0 / 3.0);\n"+
        "        behind = col;\n"+
        "    }\n"+
        "    float2 uv = (cc / halfSize) * 0.5 + 0.5;\n"+
        "    half3 tint;\n"+
        "    if (splitFlag > 0.5) tint = mix(leftColor.rgb, rightColor.rgb, half(smoothstep(0.478, 0.522, uv.x)));\n"+
        "    else tint = leftColor.rgb;\n"+
        "    if (paleFlag > 0.5) tint = mix(tint, half3(1.0), half(0.82));\n"+
        // v16.71 colour calibration (owner: 颜色校对,别变淡):
        // old tintA 0.80 over the pale backdrop + 0.16 white
        // vertical wash lifted dark/saturated swatches by up to
        // ~65/255 (克莱因蓝 #012696 showed ~#405CA9, 极夜黑
        // #000000 ~#3F4241 at pill centre). Tint now near-opaque
        // with a 1.12 saturation lift and only a whisper of
        // vertical modelling; glass read comes from edge
        // refraction/dispersion/specular, not body wash.
        "    else { half tl = dot(tint, half3(0.213, 0.715, 0.072)); tint = clamp(mix(half3(tl), tint, half(1.12)), half3(0.0), half3(1.0)); }\n"+
        "    tint = mix(mix(tint, half3(1.0), half(0.03)), mix(tint, half3(0.0), half(0.04)), half(uv.y));\n"+
        "    float edge = smoothstep(refractionHeight, 0.0, -sd);\n"+
        "    float tintA = (paleFlag > 0.5 ? 0.94 : 0.96) - edge * 0.14;\n"+
        "    half3 col = mix(behind, tint, half(clamp(tintA, 0.0, 1.0)));\n"+
        // upstream DefaultHighlight: pow(abs(dot(grad, light)), falloff),
        // localised to the rim by SDF distance
        "    float rim = exp(sd / (3.0 * dp1));\n"+
        // v17.106 upstream HighlightStyle.Default (angle 45,
        // falloff 1): pow(abs(dot(grad, normal)), falloff),
        // blended under the owner's non-uniform rim direction.
        "    float hiDef = pow(abs(dot(grad, float2(0.7071, 0.7071))), 1.0);\n"+
        "    float hi = pow(max(dot(grad, normalize(float2(-0.45, -0.89))), 0.0), 1.6) + 0.32 * pow(max(dot(grad, normalize(float2(0.45, 0.89))), 0.0), 3.0) + 0.35 * hiDef;\n"+
        "    col += half3(1.0) * half(hi * rim * (0.38 + selectedFlag * 0.18));\n"+
        "    float band = smoothstep(0.30, 0.0, uv.y);\n"+
        "    col += half3(1.0) * half(band * band * 0.07);\n"+
        "    float caustic = smoothstep(0.72, 1.0, uv.y) * edge;\n"+
        "    col += half3(1.0) * half(caustic * 0.09);\n"+
        "    return half4(clamp(col, half3(0.0), half3(1.0)), 1.0);\n"+
        "}\n";
        static boolean draw(Canvas c,Paint p,RectF rf,float rad,int left,int right,
                boolean split,boolean chip,boolean selected,float bgY,
                int bgTop,int bgBottom,int glowA,int glowB,int dp1){
            if(failed)return false;
            try{
                if(shader==null)shader=new android.graphics.RuntimeShader(AGSL);
                float W=rf.width(),H=rf.height();
                shader.setFloatUniform("center",rf.centerX(),rf.centerY());
                shader.setFloatUniform("halfSize",W/2f,H/2f);
                shader.setFloatUniform("radius",rad);
                // v17.106 catalog LiquidButton recipe:
                // vibrancy() + blur(2dp) + lens(12dp, 24dp),
                // chromaticAberration = 1 (upstream value).
                shader.setFloatUniform("refractionHeight",Math.min(12f*dp1,H*0.46f));
                shader.setFloatUniform("refractionAmount",-Math.min(24f*dp1,H*0.55f));
                shader.setFloatUniform("dispersionScale",1.0f/Math.max(1f,(W/2f)*(H/2f)));
                shader.setFloatUniform("blurRadius",2f*dp1);
                shader.setFloatUniform("depthEffect",0.35f);
                shader.setFloatUniform("splitFlag",split?1f:0f);
                shader.setFloatUniform("paleFlag",chip?1f:0f);
                shader.setFloatUniform("selectedFlag",selected?1f:0f);
                shader.setFloatUniform("bgY",bgY);
                shader.setFloatUniform("dp1",(float)dp1);
                shader.setColorUniform("leftColor",left);
                shader.setColorUniform("rightColor",right);
                shader.setColorUniform("bgTop",darkTheme()?0xFF141926:bgTop);
                shader.setColorUniform("bgBottom",darkTheme()?0xFF0D1017:bgBottom);
                shader.setColorUniform("glowA",glowA);
                shader.setColorUniform("glowB",glowB);
                p.setColor(0xFFFFFFFF);
                p.setShader(shader);
                c.drawRoundRect(rf,rad,rad,p);
                p.setShader(null);p.setColor(0xFFFFFFFF);
                return true;
            }catch(Throwable t){failed=true;return false;}
        }
        static boolean drawSurface(Canvas c,Paint p,RectF rf,float rad,
                int hi,int mid,int lo,float tintA,boolean diffuse,
                boolean dark,float edgeFade,int bgTop,int bgBottom,
                int glowA,int glowB,int dp1){
            return drawSurface(c,p,rf,rad,hi,mid,lo,tintA,diffuse,
                dark,edgeFade,bgTop,bgBottom,glowA,glowB,dp1,1f);
        }
        static boolean drawSurface(Canvas c,Paint p,RectF rf,float rad,
                int hi,int mid,int lo,float tintA,boolean diffuse,
                boolean dark,float edgeFade,int bgTop,int bgBottom,
                int glowA,int glowB,int dp1,float edgeScale){
            return LiquidSurface.draw(c,p,rf,rad,hi,mid,lo,tintA,
                diffuse,dark,edgeFade,bgTop,bgBottom,glowA,glowB,dp1,
                edgeScale);
        }
        // v17.25 elliptical corner radii (rx!=ry): clip follows the
        // ellipse, shader SDF uses ry - query segment pill enlarged
        // arc stays concentric with its track (owner screenshot).
        static boolean drawSurfaceXY(Canvas c,Paint p,RectF rf,float radX,float radY,
                int hi,int mid,int lo,float tintA,
                int bgTop,int bgBottom,int glowA,int glowB,int dp1){
            return drawSurfaceXY(c,p,rf,radX,radY,hi,mid,lo,tintA,
                bgTop,bgBottom,glowA,glowB,dp1,0f);
        }
        // v17.106: pressProgress = catalog damped-drag press
        // progress (our lift), drives InnerShadow + Highlight.
        static boolean drawSurfaceXY(Canvas c,Paint p,RectF rf,float radX,float radY,
                int hi,int mid,int lo,float tintA,
                int bgTop,int bgBottom,int glowA,int glowB,int dp1,
                float pressProgress){
            return LiquidSurface.draw(c,p,rf,radY,hi,mid,lo,tintA,
                false,false,1f,bgTop,bgBottom,glowA,glowB,dp1,1f,radX,
                pressProgress);
        }
    }

    // v16.66: generic liquid-glass surface (all UI). Same Kyant
    // SDF refraction/dispersion/specular maths as the theme-pill
    // shader above, generalised: hi/mid/lo tint stops (or diffuse
    // 主色/撞色 blobs for cards), tint alpha, dark-summary mode.
    // One shared RuntimeShader; uniforms set per surface, so
    // scrolling allocates nothing and replays one GPU pass per
    // card instead of the old 3-5 gradient fills.
    static class LiquidSurface{
        static android.graphics.RuntimeShader shader=null;
        static boolean failed=false;
        static final String AGSL=
        "uniform float2 center;\n"+
        "uniform float2 halfSize;\n"+
        "uniform float radius;\n"+
        "uniform float refractionHeight;\n"+
        "uniform float refractionAmount;\n"+
        "uniform float dispersionScale;\n"+
        "uniform float blurRadius;\n"+ // v17.106 upstream blur() stage
        "uniform float depthEffect;\n"+ // v17.106 upstream lens depthEffect
        "uniform float pressProgress;\n"+ // v17.106 catalog pill press progress
        "uniform float dp1;\n"+
        "uniform float tintA;\n"+
        "uniform float diffuseFlag;\n"+
        "uniform float darkFlag;\n"+
        "uniform float edgeFade;\n"+
        "uniform float edgeScale;\n"+
        "uniform float clearFlag;\n"+ // v17.73 clear(control)/regular(content)
        "layout(color) uniform half4 hiColor;\n"+
        "layout(color) uniform half4 midColor;\n"+
        "layout(color) uniform half4 loColor;\n"+
        "layout(color) uniform half4 bgTop;\n"+
        "layout(color) uniform half4 bgBottom;\n"+
        "layout(color) uniform half4 glowA;\n"+
        "layout(color) uniform half4 glowB;\n"+
        "float2 gradSdRoundedRect(float2 coord, float2 halfSize, float radius) {\n"+
        "    float2 cornerCoord = abs(coord) - (halfSize - float2(radius));\n"+
        "    if (cornerCoord.x > 0.0 || cornerCoord.y > 0.0) {\n"+
        "        float2 v = max(cornerCoord, 0.0);\n"+
        "        return sign(coord) * (v * inversesqrt(max(dot(v, v), 1e-6)));\n"+
        "    } else {\n"+
        "        float gradX = step(cornerCoord.y, cornerCoord.x);\n"+
        "        return sign(coord) * float2(gradX, 1.0 - gradX);\n"+
        "    }\n"+
        "}\n"+
        "float sdRoundedRect(float2 coord, float2 halfSize, float radius) {\n"+
        "    float2 cornerCoord = abs(coord) - (halfSize - float2(radius));\n"+
        "    float outside = length(max(cornerCoord, 0.0)) - radius;\n"+
        "    float inside = min(max(cornerCoord.x, cornerCoord.y), 0.0);\n"+
        "    return outside + inside;\n"+
        "}\n"+
        "float circleMap(float x) { return 1.0 - sqrt(max(0.0, 1.0 - x * x)); }\n"+
                "half3 vibrancy(half3 c) {\n"+
        "    half luma = dot(c, half3(0.213, 0.715, 0.072));\n"+
        "    return clamp(mix(half3(luma), c, half(1.5)), half3(0.0), half3(1.0));\n"+
        "}\n"+
        "half3 backdrop(float2 p) {\n"+
        // v17.106: upstream effect chain is vibrancy() then
        // blur(radius) then lens(). The sampled content here is
        // analytic (gradient + gaussian aurora glows + silk
        // banding), so the blur stage is evaluated in closed
        // form instead of with a bitmap snapshot: a gaussian
        // blur widens each glow (r^2 -> r^2 + blur^2) and scales
        // its amplitude by r^2/(r^2+blur^2), leaves the linear
        // gradient unchanged, and attenuates the silk banding
        // by exp(-0.5*(k*blur)^2). Vibrancy (saturation 1.5) is
        // applied to the source colours first, as upstream.
        // No offscreen capture, so scrolling cannot flicker or
        // lag the way the deleted v17.76-86 sampler did.
        "    float t = clamp((p.y + p.x * 0.35) / (1500.0 * dp1), 0.0, 1.0);\n"+
        "    half3 col = mix(vibrancy(bgTop.rgb), vibrancy(bgBottom.rgb), half(t));\n"+
        "    float2 ga = p - float2(60.0 * dp1, 240.0 * dp1);\n"+
        "    float2 gb = p - float2(300.0 * dp1, 900.0 * dp1);\n"+
        "    float ra = 340.0 * dp1; float rb = 420.0 * dp1;\n"+
        "    float b2 = blurRadius * blurRadius;\n"+
        "    float ra2 = ra * ra + b2; float rb2 = rb * rb + b2;\n"+
        "    col += vibrancy(glowA.rgb) * half(0.26 * (ra * ra / ra2) * exp(-dot(ga, ga) / ra2));\n"+
        "    col += vibrancy(glowB.rgb) * half(0.22 * (rb * rb / rb2) * exp(-dot(gb, gb) / rb2));\n"+
        "    float kw = 0.0636 * blurRadius / dp1;\n"+
        "    col += half3(half(0.012 * exp(-0.5 * kw * kw) * sin((p.x + p.y) * 0.045 / dp1)));\n"+
        "    return col;\n"+
        "}\n"+
        "half4 main(float2 coord) {\n"+
        "    float2 cc = coord - center;\n"+
        "    float sd = sdRoundedRect(cc, halfSize, radius);\n"+
        "    float2 grad = gradSdRoundedRect(cc, halfSize, min(radius * 1.5, min(halfSize.x, halfSize.y)));\n"+ // v17.106 upstream gradRadius
        "    float cLen2 = dot(cc, cc);\n"+
        "    if (cLen2 > 1e-6) grad = normalize(grad + depthEffect * cc * inversesqrt(cLen2));\n"+
        "    float d = 0.0;\n"+
        "    if (-sd < refractionHeight) d = circleMap(1.0 + sd / refractionHeight) * refractionAmount;\n"+
        "    float2 delta = d * grad;\n"+
        "    float2 sampleP = coord + delta;\n"+
        "    half3 behind;\n"+
        "    float dispI = (cc.x * cc.y) * dispersionScale;\n"+
        "    float2 disp = delta * dispI;\n"+
        
        "    if (dot(disp, disp) < 1e-4) {\n"+
        "        behind = backdrop(sampleP);\n"+
        "    } else {\n"+
        "        float2 s1 = disp * (1.0 / 3.0); float2 s2 = disp * (2.0 / 3.0);\n"+
        "        half3 col = half3(0.0);\n"+
        "        half3 red = backdrop(sampleP + disp);\n"+
        "        col.r += red.r * half(2.0 / 7.0);\n"+
        "        half3 orange = backdrop(sampleP + s2);\n"+
        "        col.r += orange.r * half(2.0 / 7.0); col.g += orange.g * half(1.0 / 7.0);\n"+
        "        half3 yellow = backdrop(sampleP + s1);\n"+
        "        col.r += yellow.r * half(2.0 / 7.0); col.g += yellow.g * half(2.0 / 7.0);\n"+
        "        half3 green = backdrop(sampleP);\n"+
        "        col.g += green.g * half(2.0 / 7.0);\n"+
        "        half3 cyan = backdrop(sampleP - s1);\n"+
        "        col.g += cyan.g * half(2.0 / 7.0); col.b += cyan.b * half(1.0 / 3.0);\n"+
        "        half3 blue = backdrop(sampleP - s2);\n"+
        "        col.b += blue.b * half(1.0 / 3.0);\n"+
        "        half3 purple = backdrop(sampleP - disp);\n"+
        "        col.r += purple.r * half(1.0 / 7.0); col.b += purple.b * half(1.0 / 3.0);\n"+
        "        behind = col;\n"+
        "    }\n"+
        "    float2 uv = (cc / halfSize) * 0.5 + 0.5;\n"+
        "    half3 tint;\n"+
        "    if (diffuseFlag > 0.5) {\n"+
        // v16.42/57 diffuse blobs: 主色 TL, 撞色 BR, mid TR+BL,
        // whole height covered, no grey bottom on tall cards.
        "        float aspect = halfSize.x / max(halfSize.y, 1.0);\n"+
        "        float2 q = float2(uv.x * aspect, uv.y);\n"+
        "        float g1 = exp(-dot(q - float2(0.16 * aspect, 0.10), q - float2(0.16 * aspect, 0.10)) * 2.6);\n"+
        "        float g2 = exp(-dot(q - float2(0.86 * aspect, 0.95), q - float2(0.86 * aspect, 0.95)) * 2.6);\n"+
        "        float g3 = exp(-dot(q - float2(0.78 * aspect, 0.05), q - float2(0.78 * aspect, 0.05)) * 3.4);\n"+
        "        float g4 = exp(-dot(q - float2(0.14 * aspect, 0.92), q - float2(0.14 * aspect, 0.92)) * 3.0);\n"+
        "        half3 midC = mix(hiColor.rgb, loColor.rgb, half(0.5));\n"+
        "        float bs = darkFlag > 0.5 ? 0.38 : 0.74;\n"+
        "        tint = midColor.rgb;\n"+
        "        tint = mix(tint, hiColor.rgb, half(clamp(g1 * bs, 0.0, 1.0)));\n"+
        "        tint = mix(tint, loColor.rgb, half(clamp(g2 * bs, 0.0, 1.0)));\n"+
        "        tint = mix(tint, midC, half(clamp(g3 * bs * 0.7, 0.0, 1.0)));\n"+
        "        tint = mix(tint, midC, half(clamp(g4 * bs * 0.85, 0.0, 1.0)));\n"+
        "    } else {\n"+
        "        float t = clamp((uv.x + uv.y) * 0.5, 0.0, 1.0);\n"+
        "        tint = t < 0.5 ? mix(hiColor.rgb, midColor.rgb, half(t * 2.0))\n"+
        "                       : mix(midColor.rgb, loColor.rgb, half((t - 0.5) * 2.0));\n"+
        "    }\n"+
        "    float edge = smoothstep(refractionHeight, 0.0, -sd);\n"+
        "    float mixAmt = clamp(tintA * (clearFlag > 0.5 ? 0.88 : 0.98), 0.34, 0.86);\n"+
        "    mixAmt -= edge * (darkFlag > 0.5 ? 0.06 : 0.22) * (0.35 + 0.65 * edgeScale);\n"+
        "    half3 col = mix(behind, tint, half(clamp(mixAmt, 0.0, 1.0)));\n"+
        "    float rim = exp(sd / ((0.85 + 0.75 * edgeScale) * dp1));\n"+
        "    float hiDef = pow(abs(dot(grad, float2(0.7071, 0.7071))), 1.0);\n"+ // v17.106 upstream Default highlight angle45/falloff1
        "    float hi = pow(max(dot(grad, normalize(float2(-0.45, -0.89))), 0.0), 1.6) + 0.32 * pow(max(dot(grad, normalize(float2(0.45, 0.89))), 0.0), 3.0) + 0.35 * hiDef;\n"+ // v17.73 non-uniform rim: left-top key + right-bottom weak bounce
        // v17.106 catalog pill: Highlight alpha = pressProgress,
        // so the rim strengthens while pressed, rest unchanged.
        "    col += half3(1.0) * half(hi * rim * (clearFlag > 0.5 ? 0.46 : 0.34) * (0.30 + 0.70 * edgeScale) * edgeFade * (1.0 + 0.55 * pressProgress));\n"+
        // v17.106 upstream InnerShadow (black 0.15, offset down,
        // radius 8dp * pressProgress in the catalog pill):
        // analytic SDF form - inside the shape but outside the
        // downward-shifted shape, softened by the blur radius.
        // Press-only, so resting cards/capsules are unchanged
        // and no second border appears at rest.
        "    if (pressProgress > 0.001) {\n"+
        "        float iOff = 8.0 * dp1 * pressProgress;\n"+
        "        float iBlur = max(1.0, 8.0 * dp1 * pressProgress);\n"+
        "        float sdShift = sdRoundedRect(cc - float2(0.0, iOff), halfSize, radius);\n"+
        "        float inner = smoothstep(-iBlur, iBlur, sdShift) * smoothstep(0.0, -2.0 * dp1, sd);\n"+
        "        col *= half(1.0 - 0.15 * pressProgress * inner);\n"+
        "    }\n"+
        "    float band = smoothstep(0.30, 0.0, uv.y);\n"+
        "    col += half3(1.0) * half(band * band * (darkFlag > 0.5 ? 0.05 : 0.10) * (0.40 + 0.60 * edgeScale) * edgeFade);\n"+
        "    float caustic = smoothstep(0.72 + 0.10 * (1.0 - edgeScale), 1.0, uv.y) * edge;\n"+
        "    col += half3(1.0) * half(caustic * 0.11 * edgeScale * edgeFade);\n"+
        "    float alpha = clamp(0.46 + 0.52 * tintA, 0.0, 1.0);\n"+
        "    col = clamp(col, half3(0.0), half3(1.0));\n"+
        "    return half4(col * half(alpha), half(alpha));\n"+
        "}\n";
        static boolean draw(Canvas c,Paint p,RectF rf,float rad,
                int hi,int mid,int lo,float tintA,boolean diffuse,
                boolean dark,float edgeFade,int bgTop,int bgBottom,
                int glowA,int glowB,int dp1,float edgeScale){
            return draw(c,p,rf,rad,hi,mid,lo,tintA,diffuse,dark,
                edgeFade,bgTop,bgBottom,glowA,glowB,dp1,edgeScale,rad,0f);}
        static boolean draw(Canvas c,Paint p,RectF rf,float rad,
                int hi,int mid,int lo,float tintA,boolean diffuse,
                boolean dark,float edgeFade,int bgTop,int bgBottom,
                int glowA,int glowB,int dp1,float edgeScale,float radX){
            return draw(c,p,rf,rad,hi,mid,lo,tintA,diffuse,dark,
                edgeFade,bgTop,bgBottom,glowA,glowB,dp1,edgeScale,radX,0f);}
        static boolean draw(Canvas c,Paint p,RectF rf,float rad,
                int hi,int mid,int lo,float tintA,boolean diffuse,
                boolean dark,float edgeFade,int bgTop,int bgBottom,
                int glowA,int glowB,int dp1,float edgeScale,float radX,
                float pressProgress){
            if(failed)return false;
            try{
                if(shader==null)shader=new android.graphics.RuntimeShader(AGSL);
                float W=rf.width(),H=rf.height();
                if(W<=0||H<=0)return false;
                boolean clear=H<92f*dp1; // controls clear, content regular
                // v17.106 catalog recipes: LiquidButton
                // blur(2dp)+lens(12dp,24dp) for controls,
                // LiquidBottomTabs blur(8dp)+lens(24dp,24dp)
                // for larger content surfaces.
                float refrH=Math.min((clear?12f:24f)*dp1,H*0.46f);
                shader.setFloatUniform("center",rf.centerX(),rf.centerY());
                shader.setFloatUniform("halfSize",W/2f,H/2f);
                shader.setFloatUniform("radius",rad);
                shader.setFloatUniform("refractionHeight",Math.max(1f,refrH));
                shader.setFloatUniform("refractionAmount",-Math.min(24f*dp1,H*0.55f));
                shader.setFloatUniform("dispersionScale",1.0f/Math.max(1f,(W/2f)*(H/2f))); // upstream chromaticAberration=1
                shader.setFloatUniform("blurRadius",(clear?2f:8f)*dp1);
                shader.setFloatUniform("depthEffect",0.35f);
                shader.setFloatUniform("pressProgress",Math.max(0f,Math.min(1f,pressProgress)));
                shader.setFloatUniform("dp1",(float)dp1);
                shader.setFloatUniform("tintA",Math.max(0f,Math.min(1f,tintA)));
                shader.setFloatUniform("diffuseFlag",diffuse?1f:0f);
                shader.setFloatUniform("darkFlag",dark?1f:0f);
                shader.setFloatUniform("edgeFade",edgeFade);
                shader.setFloatUniform("edgeScale",edgeScale);
                shader.setFloatUniform("clearFlag",clear?1f:0f);
                shader.setColorUniform("hiColor",0xFF000000|hi);
                shader.setColorUniform("midColor",0xFF000000|mid);
                shader.setColorUniform("loColor",0xFF000000|lo);
                shader.setColorUniform("bgTop",darkTheme()?0xFF141926:bgTop);
                shader.setColorUniform("bgBottom",darkTheme()?0xFF0D1017:bgBottom);
                shader.setColorUniform("glowA",glowA);
                shader.setColorUniform("glowB",glowB);
                p.setColor(0xFFFFFFFF);
                p.setShader(shader);
                c.drawRoundRect(rf,radX,rad,p);
                p.setShader(null);p.setColor(0xFFFFFFFF);
                return true;
            }catch(Throwable t){failed=true;return false;}
        }
    }
    void showThemeChooser(boolean first){
        themeJiggleViews.clear(); // v16.89 registry rebuilt below
        LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(24),dp(24),dp(24),dp(20));
        TextView title=tv(first?"你是男生还是女生？":"界面颜色",20,INK,true);
        title.setGravity(Gravity.CENTER);box.addView(title);
        TextView sub=tv(first?"选一下，淳记账会换上适合你的界面颜色，之后也能在资产页改。"
                             :"选一个撞色主题，主色和撞色一起换到背景、卡片和胶囊上。长按胶囊拖动可调整顺序，点空白处或胶囊完成。",13,SUB,false);
        sub.setGravity(Gravity.CENTER);sub.setLineSpacing(0,1.3f);
        sub.setPadding(dp(6),dp(10),dp(6),dp(14));box.addView(sub);
        GlassDialog dlg=new GlassDialog(this);
        Button boy=new Button(this),girl=new Button(this);
        boy.setText("👦  男生 · 蓝色界面"+(!first&&currentTheme<0&&!girlTheme?"  ✓":""));
        girl.setText("👧  女生 · 粉色界面"+(!first&&currentTheme<0&&girlTheme?"  ✓":""));
        for(Button b:new Button[]{boy,girl}){
            b.setAllCaps(false);b.setTextSize(16);b.setElevation(0);
            b.setTextColor(Color.WHITE);b.setTypeface(Typeface.DEFAULT_BOLD);
            b.setStateListAnimator(null);b.setMinWidth(0);b.setMinimumWidth(0);
            b.setMinHeight(0);b.setMinimumHeight(0);pressAnim(b);}
        boy.setBackground(new ThemeGlassDrawable(BLUE,BLUE,false,
            !first&&currentTheme<0&&!girlTheme).bgY(dp(150)));
        boy.setElevation(0);
        girl.setBackground(new ThemeGlassDrawable(PINK,PINK,false,
            !first&&currentTheme<0&&girlTheme).bgY(dp(222)));
        girl.setElevation(0);
        boy.setOnClickListener(v->{
            if(themeEditMode){exitThemeEdit();return;}
            chooseTheme(false,dlg);});
        girl.setOnClickListener(v->{
            if(themeEditMode){exitThemeEdit();return;}
            chooseTheme(true,dlg);});
        // v16.60: bounds compensated for the drawable shadow inset
        // (7dp sides, 4+8dp vertical) so the visible pill is exactly
        // its pre-v16.59 size; margins shrink by the same 12dp so
        // visual gaps are unchanged too.
        boy.setPadding(0,0,0,dp(4));girl.setPadding(0,0,0,dp(4));
        LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,dp(68));
        bp.leftMargin=-dp(7);bp.rightMargin=-dp(7);box.addView(boy,bp);
        LinearLayout.LayoutParams gp=new LinearLayout.LayoutParams(-1,dp(68));
        gp.leftMargin=-dp(7);gp.rightMargin=-dp(7);
        gp.topMargin=0;box.addView(girl,gp);
        themeJiggleViews.add(boy); themeJiggleViews.add(girl);
        // v14.7 搭配好的主题: one tap recolours backdrop, cards
        // and every capsule in a coordinated palette.
        TextView themeLab=tv("撞色主题（一键选，左色 × 右色）",13,SUB,true);
        themeLab.setPadding(dp(2),dp(10),0,dp(2));box.addView(themeLab);
        // v14.9: one full-width row per theme, all equal width/height
        // (owner: 胶囊文字换行挤、大小不一、布局难看). The name sits
        // on a white chip centred over the hard two-colour split, so
        // it never wraps, never squeezes, and stays readable on both
        // dark and pale halves; the colours themselves stay exact.
        // v16.77: capsules live in their own list so a long-press
        // drag reorders only them (男生蓝/女生粉 stay pinned on top);
        // the order persists via ui_theme_order.
        LinearLayout themeList=new LinearLayout(this);
        themeList.setOrientation(LinearLayout.VERTICAL);
        themeList.setClipChildren(false);themeList.setClipToPadding(false);
        box.addView(themeList,new LinearLayout.LayoutParams(-1,-2));
        int[] themeOrder=loadThemeOrder();
        for(int pos=0;pos<themeOrder.length;pos++){
            final int ti=themeOrder[pos];
            FrameLayout row=new FrameLayout(this);
            row.setTag(ti);
            row.setBackground(new ThemeGlassDrawable(
                THEME_SWATCH[ti][0],THEME_SWATCH[ti][1],false,
                !first&&currentTheme==ti).bgY(dp(330+pos*64)));
            row.setElevation(0);
            row.setContentDescription(THEME_NAMES[ti]+"主题");
            row.setClickable(true);row.setLongClickable(true);
            TextView chip=tv(THEME_NAMES[ti]
                +(!first&&currentTheme==ti?"  ✓":""),15,0xFF1D1D1F,true);
            chip.setSingleLine(true);
            chip.setGravity(Gravity.CENTER);
            chip.setPadding(dp(21),dp(9),dp(21),dp(11));chip.setTranslationY(-dp(2));
            chip.setBackground(new ThemeGlassDrawable(
                THEME_SWATCH[ti][0],THEME_SWATCH[ti][1],true,
                !first&&currentTheme==ti).bgY(dp(330+pos*64)));
            chip.setElevation(0);
            row.addView(chip,new FrameLayout.LayoutParams(-2,-2,Gravity.CENTER));
            row.setOnClickListener(v->{
                if(System.currentTimeMillis()<suppressClickUntil)return;
                if(themeEditMode)return; // edit mode: never select
                chooseCuratedTheme(ti,dlg);});
            row.setOnLongClickListener(v->{
                themeDragDownRawY=themeDragLastRawY;
                startThemeDrag(v);
                return true;});
            // Touch: iOS press shrink when idle (same as pressAnim);
            // once the long-press lifts the capsule, moves drag it
            // 1:1 with the finger and up/cancel drops it elastically.
            // Returning false while idle keeps click/long-click and
            // ScrollView interception (scroll before long-press) alive.
            row.setOnTouchListener((view,e)->{
                // v16.79 edit mode: claim the gesture on the capsule
                // (else the ScrollView intercepts the first MOVE and
                // the drag never starts), drag past a small threshold
                // without needing another long-press. A tap (no drag)
                // exits edit without selecting (v16.95). Blank areas
                // still scroll and exit on tap.
                if(themeEditMode){
                    switch(e.getActionMasked()){
                        case MotionEvent.ACTION_DOWN:
                            // v17.55 (owner: 长按进入编辑模式有时卡住拖不动):
                            // theme row has NO wrapper (unlike account rows),
                            // the row itself is the drag unit. Candidate was
                            // set to view.getParent() (the list), so the MOVE
                            // check candidate==view never passed and no drag
                            // could start in edit mode.
                            if(themeDragging&&themeDragView!=view)
                                endThemeDrag(true); // clear any stale drag
                            // Settle previous drop's landing animation so
                            // grabbing the next capsule right away drags
                            // cleanly instead of fighting the animator.
                            view.animate().cancel();
                            view.setTranslationY(0f);
                            view.setScaleX(1f);view.setScaleY(1f);
                            view.setZ(0f);
                            themeDragCandidate=view;
                            themeDragDownRawY=e.getRawY();
                            themeDragLastRawY=e.getRawY();
                            if(view.getParent()!=null)
                                view.getParent()
                                    .requestDisallowInterceptTouchEvent(true);
                            return true;
                        case MotionEvent.ACTION_MOVE:
                            themeDragLastRawY=e.getRawY();
                            if(themeDragCandidate==view&&!themeDragging
                               &&Math.abs(e.getRawY()-themeDragDownRawY)>dp(4))
                                startThemeDrag(view);
                            if(themeDragging&&themeDragView==view)
                                updateThemeDragPosition();
                            return true;
                        case MotionEvent.ACTION_UP:
                        case MotionEvent.ACTION_CANCEL:
                            // v16.95: tap (not drag) on capsule exits edit, no select
                            boolean tapExit=e.getActionMasked()==MotionEvent.ACTION_UP
                                &&!themeDragging
                                &&Math.abs(e.getRawY()-themeDragDownRawY)<=dp(12)
                                &&e.getEventTime()-e.getDownTime()<450;
                            if(themeDragging&&themeDragView==view)
                                endThemeDrag(e.getActionMasked()
                                    ==MotionEvent.ACTION_CANCEL);
                            themeDragCandidate=null;
                            if(tapExit)exitThemeEdit();
                            if(view.getParent()!=null)
                                view.getParent()
                                    .requestDisallowInterceptTouchEvent(false);
                            return true;
                    }
                    return true;
                }
                switch(e.getActionMasked()){
                    case MotionEvent.ACTION_DOWN:
                        themeDragDownRawY=e.getRawY();
                        themeDragLastRawY=e.getRawY();
                        view.animate().cancel();
                        view.animate().scaleX(0.986f).scaleY(0.986f)
                            .setDuration(70)
                            .setInterpolator(new DecelerateInterpolator(1.6f)).start();
                        return false;
                    case MotionEvent.ACTION_MOVE:
                        themeDragLastRawY=e.getRawY();
                        if(themeDragging&&themeDragView==view){ // v17.55 was view.getParent(): drag never moved/ended, state stuck
                            updateThemeDragPosition();return true;}
                        return false;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        if(themeDragging&&themeDragView==view){
                            endThemeDrag(e.getActionMasked()==MotionEvent.ACTION_CANCEL);
                            return true;}
                        view.animate().cancel();
                        if(e.getActionMasked()==MotionEvent.ACTION_CANCEL){
                            view.setScaleX(1f);view.setScaleY(1f);view.setAlpha(1f);
                        }else{
                            view.animate().scaleX(1f).scaleY(1f).setDuration(120)
                                .setInterpolator(new DecelerateInterpolator(1.6f)).start();
                        }
                        return false;
                }
                return false;});
            LinearLayout.LayoutParams rp=
                new LinearLayout.LayoutParams(-1,dp(66));
            rp.leftMargin=-dp(7);rp.rightMargin=-dp(7);
            rp.topMargin=-dp(2);themeList.addView(row,rp);
        }
        if(first){dlg.setCanceledOnTouchOutside(false);dlg.setCancelable(false);}
        {ScrollView sv=new ScrollView(this);
            themeDragScroll=sv; // v16.77 drag edge auto-scroll target
            // v16.86 (owner: 选择颜色的地方滑动不要有音效):
            // no scroll tick listener on the colour list.
            dlg.setOnDismissListener(d->{
                dragHandler.removeCallbacks(themeDragPhysics);
                dragHandler.removeCallbacks(themeDragAutoScroll);
                exitThemeEdit();
                themeDragging=false;themeDragView=null;
                themeDragCandidate=null;themeDragScroll=null;});
            // Back exits edit mode first, like delete-mode jiggle.
            dlg.setOnKeyListener((d,keyCode,event)->{
                if(keyCode==KeyEvent.KEYCODE_BACK
                   &&event.getAction()==KeyEvent.ACTION_UP
                   &&themeEditMode){exitThemeEdit();return true;}
                return false;});
            exitThemeEditOnBlankTap(box);
            exitThemeEditOnBlankTap(themeList);
            exitThemeEditOnBlankTap(sv);
            sv.setVerticalScrollBarEnabled(false);
            sv.setOverScrollMode(View.OVER_SCROLL_NEVER);
            // v16.76 (owner: 取消键能不能固定): the theme list
            // scrolls on its own and 取消 is pinned to the dialog
            // bottom, outside the ScrollView, so it is always
            // reachable without scrolling to the end. The list
            // clips to its viewport so rows slide under the
            // fixed footer boundary instead of painting over it.
            sv.setClipChildren(true);sv.setClipToPadding(true);
            box.setClipChildren(false);box.setClipToPadding(false);
            if(!first)box.setPadding(dp(24),dp(24),dp(24),dp(4));
            sv.addView(box);
            int maxH=getResources().getDisplayMetrics().heightPixels-dp(150);
            int totalH=Math.min(dp(660),Math.max(dp(420),maxH));
            LinearLayout root=new LinearLayout(this);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setClipChildren(false);root.setClipToPadding(false);
            root.addView(sv,new LinearLayout.LayoutParams(-1,0,1f));
            if(!first){
                Button cancel=pillButton("取消",0);
                LinearLayout.LayoutParams cp=
                    new LinearLayout.LayoutParams(-1,dp(52));
                cp.leftMargin=dp(24);cp.rightMargin=dp(24);
                cp.topMargin=dp(6);cp.bottomMargin=dp(20);
                root.addView(cancel,cp);
                themeJiggleViews.add(cancel);
                cancel.setOnClickListener(v->{
                    // Edit mode: tap only exits edit, never dismiss.
                    if(themeEditMode){exitThemeEdit();return;}
                    dlg.dismiss();});
            }
            exitThemeEditOnBlankTap(root);
            root.setLayoutParams(new FrameLayout.LayoutParams(-1,totalH));
            dlg.setContentView(root);}
        showPrepared(dlg,340,0.45f);
    }

    public void onBackPressed(){
        if(themeEditMode){exitThemeEdit();return;}
        if(jiggleMode){exitJiggle();return;}
        super.onBackPressed();
    }

    void tabDragTouch(View cell,int idx,MotionEvent e){
        float barX=cell.getLeft()+e.getX();
        switch(e.getActionMasked()){
        case MotionEvent.ACTION_DOWN:{
            tabDownBarX=tabLastBarX=tabPrevBarX=barX;tabDownAt=android.os.SystemClock.uptimeMillis();
            tabDragging=true;tabHover=tab;tabDragVibrated=false; // v17.53 hover starts at pill's tab: pressing another tab pulsed once leaving + once arriving = felt twice
            if(tabPillAnim!=null)tabPillAnim.cancel();
            tabPill.animate().cancel(); tabPill.setAlpha(1f);
            tabPill.setPivotX(tabPill.getWidth()/2f);tabPill.setPivotY(tabPill.getHeight()/2f);
            tabPill.setLayerType(View.LAYER_TYPE_NONE,null); // v17.09 hardware layer left ghost capsule at old spot
            if(tabPill instanceof LiquidPillView){
                final LiquidPillView lp=(LiquidPillView)tabPill;
                ValueAnimator la=ValueAnimator.ofFloat(lp.lift,1f);
                la.setDuration(200);la.setInterpolator(new DecelerateInterpolator(1.6f));
                la.addUpdateListener(an->{lp.lift=(Float)an.getAnimatedValue();lp.invalidate();if(tabBar!=null){tabBar.invalidate();if(tabBar.getParent() instanceof View)((View)tabBar.getParent()).invalidate();}});
                la.start();}
            float cellW=tabCells[0].getWidth(),pillW=tabPill.getWidth();
            tabPhysX=tabPill.getTranslationX()+dp(2)+pillW/2f; tabPhysV=0; tabFingerVel=0;
            tabTargetCenter=Math.max(dp(2)+cellW/2f,Math.min(dp(2)+3.5f*cellW,barX)); // v17.82 barX already mainBar coords; +dp(2) shifted capsule right, landing snapped left
            tabLastMoveAt=tabPhysLastAt=android.os.SystemClock.uptimeMillis();
            tabPill.animate().scaleX(1.22f).scaleY(1.48f).setDuration(230)
                .setInterpolator(new OvershootInterpolator(1.6f)).start();
            startTabPhysics();
            tabHoverPaint(idx);
            break;}
        case MotionEvent.ACTION_MOVE:{
            float dx=barX-tabPrevBarX;tabPrevBarX=barX;tabLastBarX=barX;
            if(tabDragging){
                long now=android.os.SystemClock.uptimeMillis();
                float dt=Math.max(1f,now-tabLastMoveAt)/1000f; tabLastMoveAt=now;
                float instV=dx/dt; // px/s
                tabFingerVel=tabFingerVel*0.55f+instV*0.45f;
                float cellW=tabCells[0].getWidth();
                tabTargetCenter=Math.max(dp(2)+cellW/2f,Math.min(dp(2)+3.5f*cellW,barX)); // v17.82 barX already mainBar coords; +dp(2) shifted capsule right, landing snapped left
            }
            break;}
        case MotionEvent.ACTION_UP:case MotionEvent.ACTION_CANCEL:{
            boolean wasDrag=tabDragging;tabDragging=false;
            if(tabPill instanceof LiquidPillView){
                final LiquidPillView lp=(LiquidPillView)tabPill;
                ValueAnimator la=ValueAnimator.ofFloat(lp.lift,0f);
                la.setDuration(260);la.setInterpolator(new DecelerateInterpolator(1.6f));
                la.addUpdateListener(an->{lp.lift=(Float)an.getAnimatedValue();lp.invalidate();if(tabBar!=null){tabBar.invalidate();if(tabBar.getParent() instanceof View)((View)tabBar.getParent()).invalidate();}});
                la.start();}
            for(int i=0;i<4;i++)if(tabCells[i]!=null)
                tabCells[i].animate().scaleX(1f).scaleY(1f).setDuration(180).start();
            stopTabPhysics();
            if(wasDrag&&e.getActionMasked()==MotionEvent.ACTION_UP){
                // v17.10 inertia: fling projects ~0.16s ahead, capsule
                // springs into that slot with overshoot (paintTabs spring)
                float cellW=tabCells[0].getWidth();
                float proj=tabPhysX+tabPhysV*0.16f;
                int target=slotTab(Math.max(0,Math.min(3,Math.round((proj-dp(2))/cellW-0.5f))));
                // quick tap (no real drag) selects tapped tab
                if(android.os.SystemClock.uptimeMillis()-tabDownAt<180&&Math.abs(barX-tabDownBarX)<dp(10))target=idx;
                if(target==tab)paintTabs(true);else switchTab(target);
            }else paintTabs(true);
            break;}
        }
    }
    void tabHoverPaint(int hover){
        for(int i=0;i<4;i++){
            tabTvs[i].setTextColor(i==hover?capColor(CAP_TAB):SUB);
            if(tabIcons[i]!=null)tabIcons[i].setLineColor(i==hover?capColor(CAP_TAB):SUB);
            if(tabCells[i]!=null){
                tabCells[i].setPivotX(tabCells[i].getWidth()/2f);
                tabCells[i].setPivotY(tabCells[i].getHeight()/2f);
                float sc=i==hover?1.18f:1f;
                tabCells[i].animate().cancel();
                tabCells[i].animate().scaleX(sc).scaleY(sc).setDuration(160)
                    .setInterpolator(new OvershootInterpolator(1.6f)).start();}}
    }
    // v17.10 Apple elastic capsule: under-damped spring chases the
    // finger with lag; speed stretches it long+thin, lag skews the
    // refraction highlight, direction changes squash+rebound.
    void startTabPhysics(){
        if(tabPhysOn)return; tabPhysOn=true; tabPhysLastAt=android.os.SystemClock.uptimeMillis();
        tabPhysRun=new Runnable(){public void run(){
            if(!tabPhysOn||tabPill==null||tabCells[0]==null)return;
            long now=android.os.SystemClock.uptimeMillis();
            float dt=Math.min(0.032f,Math.max(0.001f,(now-tabPhysLastAt)/1000f)); tabPhysLastAt=now;
            float cellW=tabCells[0].getWidth(),pillW=tabPill.getWidth();
            // spring k=260, damping ratio ~0.62 -> lively overshoot
            float k=260f,c=2f*0.62f*(float)Math.sqrt(k);
            float a=k*(tabTargetCenter-tabPhysX)-c*tabPhysV;
            tabPhysV+=a*dt; tabPhysX+=tabPhysV*dt;
            float minC=dp(2)+cellW/2f,maxC=dp(2)+3.5f*cellW;
            if(tabPhysX<minC){tabPhysX=minC;tabPhysV*=-0.35f;} // wall squash rebound
            if(tabPhysX>maxC){tabPhysX=maxC;tabPhysV*=-0.35f;}
            tabPill.setTranslationX(tabPhysX-dp(2)-pillW/2f);
            float speed=Math.abs(tabPhysV);
            float stretch=Math.min(0.26f,speed/Math.max(1f,dp(2200)));
            float lag=Math.min(0.10f,Math.abs(tabTargetCenter-tabPhysX)/Math.max(1f,dp(900)));
            tabPill.setScaleX(1.22f+Math.min(0.34f,stretch+lag));
            tabPill.setScaleY(Math.max(1.10f,1.48f-stretch*0.45f-lag*0.25f));
            tabPill.setRotation(Math.max(-2.2f,Math.min(2.2f,tabPhysV/Math.max(1f,dp(700)))));
            if(tabPill instanceof LiquidPillView){
                LiquidPillView lp=(LiquidPillView)tabPill;
                lp.velN=Math.max(-1f,Math.min(1f,tabPhysV/Math.max(1f,dp(1400)))); lp.invalidate();}
            if(tabBar!=null){tabBar.invalidate();if(tabBar.getParent() instanceof View)((View)tabBar.getParent()).invalidate();}
            int hover=slotTab(Math.max(0,Math.min(3,Math.round((tabPhysX-dp(2))/cellW-0.5f))));
            if(hover!=tabHover&&Math.abs(tabPhysX-(dp(2)+(hover+0.5f)*cellW))<cellW*0.30f){tabHover=hover;tabDragVibrated=true;hapticDragSingle();tabHoverPaint(hover);} // v17.53 hysteresis vs spring overshoot re-crossing
            dragHandler.postDelayed(this,16);
        }};
        dragHandler.post(tabPhysRun);
    }
    void stopTabPhysics(){
        tabPhysOn=false;
        if(tabPhysRun!=null)dragHandler.removeCallbacks(tabPhysRun);
        if(tabPill!=null)tabPill.animate().rotation(0f).setDuration(200).start();
        if(tabPill instanceof LiquidPillView)((LiquidPillView)tabPill).velN=0f;
    }
    void paintTabs(){paintTabs(false);}
    void paintTabs(boolean animate){
        for(int i=0;i<4;i++){tabTvs[i].setTextColor(i==tab?capColor(CAP_TAB):SUB);tabTvs[i].setBackground(null);
            if(tabIcons[i]!=null)tabIcons[i].setLineColor(i==tab?capColor(CAP_TAB):SUB);}
        if(tabSearchBar!=null)tabSearchBar.setBackground(tabSearchGlass(tab==2));
        if(tabPill==null)return;
        tabPill.animate().alpha(1f).setDuration(160).start();
        tabPill.post(()->{
            View t=tabCells[tab]!=null?tabCells[tab]:tabTvs[tab]; if(t.getWidth()<=0)return;
            FrameLayout.LayoutParams lp=(FrameLayout.LayoutParams)tabPill.getLayoutParams();
            // iOS-style selected indicator: an elongated ellipse capsule
            // covering the whole tab cell (icon + label), not a small circle
            // v17.40 pixel: pill snug in bar - 2dp gaps all round
            // (was 3dp + mismatched arc = 松松的 floating tile)
            int pillW=t.getWidth();
            // v17.31 (owner screenshot): cartoon/pixel tab-bar glass
            // reserves right/bottom room inside its bounds for the
            // offset shadow (bottom 1.5dp cartoon / 4dp pixel), so
            // the bar's visible bottom border sits that much above
            // the view bottom. With a plain 3dp top margin the pill
            // gap was 3dp on top but only 3-reserve at the bottom.
            // Centre the pill in the *visible* bar rect instead:
            // shift it up by half the reserve so the top and bottom
            // gaps to the visible border are exactly equal.
            int pillH=pixelTheme()?t.getHeight()+dp(2):t.getHeight();
            // v17.43 (owner: cartoon pill top/bottom gaps unequal):
            // v17.39 removed the offset shadow, so the bar visible
            // rect is its full bounds - the old cartoon 0.75dp
            // up-shift made top gap 2.25dp vs bottom 3.75dp.
            // Centre the pill in the actual bar height instead:
            // top and bottom gaps are equal by construction.
            int barH=tabMainBar!=null?tabMainBar.getHeight():0;
            int pillTop=barH>pillH?(barH-pillH)/2:(pixelTheme()?dp(2):dp(3));
            if(lp.width!=pillW||lp.height!=pillH||lp.topMargin!=pillTop){
                lp.width=pillW; lp.height=pillH; lp.topMargin=pillTop;
                tabPill.setLayoutParams(lp);}
            float targetX=t.getLeft();
            if(!pillPlaced||!animate){tabPill.animate().cancel();
                tabPill.setTranslationX(targetX-dp(2));tabPill.setScaleX(1f);tabPill.setScaleY(1f);tabPill.setRotation(0f);pillPlaced=true;return;} // v17.40 never rest tilted
            // Liquid pill: stretches along travel like a droplet, squashes on
            // arrival, then jelly-springs to rest. Backdrop slice redraws each
            // frame so the silk folds visibly bend through the moving lens.
            float fromX=tabPill.getTranslationX(), toX=targetX-dp(2);
            final float fromSX=tabPill.getScaleX(), fromSY=tabPill.getScaleY(), fromRot=tabPill.getRotation(); // v17.40 settle tilt to 0 in-slide (animate().cancel() killed the rotation return = 东倒西歪)
            float dist=Math.abs(toX-fromX);
            // iOS liquid-glass tab capsule (owner 2026-12-26: 惯性、
            // 挤压、变形,像苹果系统): under-damped spring (zeta
            // 0.76) overshoots the slot ~2.5% of travel and settles;
            // velocity stretches it ~1.09x / squeezes 0.95 tall at
            // peak speed, overshoot compresses it ~0.97x / 1.02 tall.
            // Travel is clamped to the end tabs so an edge arrival
            // squeezes against the bar wall instead of clipping.
            final float amp=0.07f+Math.min(0.04f,dist/Math.max(1f,t.getWidth())*0.02f);
            final float minX=0, maxX=3f*t.getWidth(); // v17.82 clamp = exact landing range (tab0 toX=0); dp(1) min made capsule jump left 1dp on animation end
            if(tabPillAnim!=null)tabPillAnim.cancel();
            tabPill.animate().cancel();
            tabPill.setPivotX(lp.width/2f); tabPill.setPivotY(lp.height/2f);
            ValueAnimator slide=ValueAnimator.ofFloat(0f,1f);
            tabPillAnim=slide;
            slide.setDuration(520);
            final IosSpring spring=new IosSpring(0.62f,12.5f); // v17.10 more overshoot
            slide.setInterpolator(spring);
            // Hardware layer for the slide: translation/scale become
            // pure GPU compositing of one texture, no per-frame redraw
            // of the glass (丝滑不掉帧); dropped again at rest.
            tabPill.setLayerType(View.LAYER_TYPE_NONE,null); // v17.09 no hardware-layer ghost on landing
            slide.addUpdateListener(an->{
                float f=(Float)an.getAnimatedValue();
                float vn=Math.max(-0.1f,Math.min(1f,springVel(spring,an.getAnimatedFraction())/5f));
                float over=Math.max(0f,f-1f);
                float x=fromX+(toX-fromX)*f;
                tabPill.setTranslationX(Math.max(minX,Math.min(maxX,x)));
                float blend=Math.min(1f,Math.max(0f,f)*1.6f);
                tabPill.setScaleX(fromSX+((1f+amp*vn-1.1f*over)-fromSX)*blend);
                tabPill.setScaleY(fromSY+((1f-0.55f*amp*vn+0.65f*over)-fromSY)*blend);
                tabPill.setRotation(fromRot*(1f-Math.min(1f,Math.max(0f,f))));
                if(tabBar!=null){tabBar.invalidate();if(tabBar.getParent() instanceof View)((View)tabBar.getParent()).invalidate();} // v17.09 repaint bar so old pill bounds clear
            });
            slide.addListener(new AnimatorListenerAdapter(){
                public void onAnimationEnd(Animator an){
                    if(tabPillAnim!=slide)return;
                    tabPillAnim=null;
                    tabPill.setTranslationX(toX);
                    tabPill.setScaleX(1f); tabPill.setScaleY(1f); tabPill.setRotation(0f);
                    tabPill.setLayerType(View.LAYER_TYPE_NONE,null);
                    tabPill.invalidate();
                }});
            slide.start();
        });
    }
    boolean transitioning=false;
    // v15.6: pages rebuild only when data changed since last build.
    // switchTab used to rebuild the target page synchronously in
    // the tap frame (DB queries + hundreds of glass views) while
    // the old page was still on screen = 切页卡顿/重叠帧.
    final boolean[] pageDirty={true,true,true,true};
    boolean fabFaded=false;
    void switchTab(int idx){
        // v16.0: v8.8 switchTab restored from dex: rebuild target,
        // old page fades/slides out (alpha->0, translationX
        // -sign*30dp, scale 0.988), new page in from alpha 0,
        // translationX sign*42dp, translationY 10dp, scale 0.986,
        // both 430ms DecelerateInterpolator(1.7). Dirty-page lazy
        // rebuild (v15.6) kept so the tap frame stays light.
        if(jiggleMode)exitJiggle();
        if(themeEditMode)exitThemeEdit();
        if(idx==tab){if(pageDirty[idx])buildPage(idx);scrollers[idx].smoothScrollTo(0,0);return;}
        if(!tabDragVibrated)hapticDragSingle(); tabDragVibrated=false;
        final int old=tab;
        final float sign=idx>old?1f:-1f;
        tab=idx; paintTabs(true);
        if(pageDirty[idx])buildPage(idx);
        transitioning=true;
        final ScrollView oldSv=scrollers[old], newSv=scrollers[idx];
        for(int i=0;i<4;i++){
            if(i==old||i==idx)continue;
            scrollers[i].animate().cancel();
            scrollers[i].setVisibility(View.GONE);
            scrollers[i].setAlpha(1f);
            scrollers[i].setTranslationX(0);scrollers[i].setTranslationY(0);
            scrollers[i].setScaleX(1f);scrollers[i].setScaleY(1f);
        }
        oldSv.animate().cancel(); newSv.animate().cancel();
        newSv.setVisibility(View.VISIBLE);
        newSv.setAlpha(0f);
        newSv.setTranslationX(sign*dp(42)); newSv.setTranslationY(dp(10));
        newSv.setScaleX(0.986f); newSv.setScaleY(0.986f);
        oldSv.setVisibility(View.VISIBLE);
        oldSv.setAlpha(1f); oldSv.setTranslationX(0); oldSv.setTranslationY(0);
        oldSv.setScaleX(1f); oldSv.setScaleY(1f);
        DecelerateInterpolator dec=new DecelerateInterpolator(1.7f);
        oldSv.animate().alpha(0f).translationX(-sign*dp(30))
            .scaleX(0.988f).scaleY(0.988f)
            .setDuration(430).setInterpolator(dec)
            .withEndAction(()->{
                if(tab!=old){
                    oldSv.setVisibility(View.GONE);
                    oldSv.setAlpha(1f); oldSv.setTranslationX(0);
                    oldSv.setTranslationY(0);
                    oldSv.setScaleX(1f); oldSv.setScaleY(1f);
                }
            }).start();
        newSv.animate().alpha(1f).translationX(0f).translationY(0f)
            .scaleX(1f).scaleY(1f)
            .setDuration(430).setInterpolator(dec)
            .withEndAction(()->{transitioning=false;}).start();
    }
    void buildPage(int idx){
        pageDirty[idx]=false;
        if(idx==0)buildHome(); else if(idx==1)buildAnalysis();
        else if(idx==2){paintAccChips();refreshQuery();}
        else if(idx==3)buildAssets();
    }
    void refreshAll(){
        // Data changed: current page rebuilds now, others are
        // marked dirty and rebuilt lazily on next switch (v15.6).
        for(int i=0;i<4;i++)pageDirty[i]=true;
        buildPage(tab);
    }

    // ---------- Header ----------
    LinearLayout header(String title,String sub,boolean monthNav){
        LinearLayout wrap=new LinearLayout(this); wrap.setOrientation(LinearLayout.VERTICAL);
        LinearLayout h=new LinearLayout(this); h.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout left=new LinearLayout(this); left.setOrientation(LinearLayout.VERTICAL);
        TextView t=tv(title,32,INK,true); t.setSingleLine(true); left.addView(t);
        if("淳记账".equals(title)){
            // Easter egg: 5 quick consecutive taps (gap <=1.5s each).
            t.setClickable(true);
            t.setOnClickListener(v->{
                long now=android.os.SystemClock.uptimeMillis();
                eggTapCount=(now-eggLastTapAt<=1500)?eggTapCount+1:1;
                eggLastTapAt=now;
                if(eggTapCount>=5){eggTapCount=0;hapticConfirm();showEasterEgg();}
            });
        }
        left.addView(tv(sub,13,SUB,false));
        h.addView(left,lpw(1));
        if(monthNav){
            Button prev=navBtn("‹"),next=navBtn("›");
            TextView mt=tv(String.format(Locale.CHINA,"%d年%d月",month.get(Calendar.YEAR),month.get(Calendar.MONTH)+1),15,INK,true);
            mt.setPadding(dp(6),dp(10),dp(6),dp(10)); mt.setSingleLine(true);
            mt.setGravity(Gravity.CENTER);
            mt.setContentDescription("选择年月");
            pressAnim(mt);
            mt.setOnClickListener(v->{hapticTick();showYearMonthPicker();});
            prev.setOnClickListener(v->{month.add(Calendar.MONTH,-1);refreshAll();});
            next.setOnClickListener(v->{month.add(Calendar.MONTH,1);refreshAll();});
            h.addView(prev,lp(dp(40),dp(40))); h.addView(mt); h.addView(next,lp(dp(40),dp(40)));
        }
        wrap.addView(h); return wrap;
    }
    Button navBtn(String s){Button b=new Button(this);b.setText(s);b.setTextSize(20);
        b.setTextColor(capColorStored[CAP_UNSEL]!=0?capTextColor(CAP_UNSEL):accent());
        b.setBackground(capGlass(CAP_UNSEL,60));
        b.setElevation(0);b.setStateListAnimator(null);b.setMinWidth(0);b.setMinHeight(0);
        b.setMinimumWidth(0);b.setMinimumHeight(0);b.setIncludeFontPadding(false);b.setPadding(0,0,dp(capReserveR()),dp(3+capReserveB()));pressAnim(b);return b;} // v17.34
    LinearLayout card(){LinearLayout c=new LinearLayout(this);c.setOrientation(LinearLayout.VERTICAL);c.setBackground(glass(28).asCard());c.setPadding(dp(20),dp(18),dp(20),dp(18));c.setElevation(0);return c;}
    void addCard(LinearLayout parent,View c,int top){LinearLayout.LayoutParams p=lp(-1,-2);p.topMargin=dp(top);parent.addView(c,p);}
    TextView section(String s){TextView t=tv(s,20,INK,true);t.setPadding(dp(2),dp(26),0,dp(10));return t;}

    // ---------- Home ----------
    void buildHome(){
        LinearLayout page=pages[0]; page.removeAllViews();
        page.addView(header("淳记账","每一笔，都算数",true));
        String m=ym(month);
        double exp=sum("SELECT COALESCE(SUM(amount),0) FROM records WHERE type=0 AND date LIKE ? AND ledger=?",m+"%",ledger());
        double inc=sum("SELECT COALESCE(SUM(amount),0) FROM records WHERE type=1 AND date LIKE ? AND ledger=?",m+"%",ledger());
        double td=sum("SELECT COALESCE(SUM(amount),0) FROM records WHERE type=0 AND date=? AND ledger=?",todayStr(),ledger());
        double tdInc=sum("SELECT COALESCE(SUM(amount),0) FROM records WHERE type=1 AND date=? AND ledger=?",todayStr(),ledger());
        // Summary dark card
        LinearLayout sc=new LinearLayout(this); sc.setOrientation(LinearLayout.VERTICAL);
        sc.setBackground(glassDark(32).asCard().asNoFrost()); sc.setPadding(dp(20),dp(24),dp(20),dp(24)); sc.setElevation(0);
        // v16.13-v16.15 (owner 2026-12-26): summary card keeps ONLY
        // 今日支出 / 今日收入, each label CENTRED directly above its
        // amount. v16.14's 47sp + autosize overlapped/clipped on his
        // phone (topRow was wrap_content, so the weighted columns
        // were never width-constrained). v16.15: topRow is
        // MATCH_PARENT, a fixed 16dp gap separates the two equal
        // columns, and the amount size is chosen by MEASURING both
        // strings against the real column width (fitAmountSp),
        // capped at 44sp, same size both sides. No autosize.
        LinearLayout topRow=new LinearLayout(this);
        float screenDp=getResources().getDisplayMetrics().widthPixels
            /getResources().getDisplayMetrics().density;
        // page padding 20+20, card padding 20+20, column gap 16,
        // minus 4dp safety so glyphs never touch the card edge.
        float colDp=(screenDp-40f-40f-16f)/2f-4f;
        String tdStr=money(td), tdIncStr=money(tdInc);
        float amtSp=Math.min(fitAmountSp(tdStr,44f,colDp),
                             fitAmountSp(tdIncStr,44f,colDp));
        LinearLayout tdCol=new LinearLayout(this); tdCol.setOrientation(LinearLayout.VERTICAL);
        TextView tdLabel=tv("今日支出",15,lightSummary()?SUB:0xFFE8EDF7,false); tdLabel.setPadding(0,0,0,dp(6));
        tdLabel.setGravity(Gravity.CENTER);
        tdCol.addView(tdLabel,lp(-1,-2));
        shownTotal=(float)td;
        final TextView total=tv(tdStr,amtSp,lightSummary()?INK:Color.WHITE,true);
        total.setSingleLine(true); total.setMaxLines(1);
        total.setEllipsize(null); total.setGravity(Gravity.CENTER);
        total.setLetterSpacing(-0.02f);
        tdCol.addView(total,lp(-1,-2));
        topRow.addView(tdCol,lpw(1));
        View colGap=new View(this);
        topRow.addView(colGap,lp(dp(16),1));
        LinearLayout tdIncCol=new LinearLayout(this); tdIncCol.setOrientation(LinearLayout.VERTICAL);
        TextView tdIncLabel=tv("今日收入",15,lightSummary()?SUB:0xFFE8EDF7,false); tdIncLabel.setPadding(0,0,0,dp(6));
        tdIncLabel.setGravity(Gravity.CENTER);
        tdIncCol.addView(tdIncLabel,lp(-1,-2));
        final TextView totalInc=tv(tdIncStr,amtSp,0xFF30D158,true);
        totalInc.setSingleLine(true); totalInc.setMaxLines(1);
        totalInc.setEllipsize(null); totalInc.setGravity(Gravity.CENTER);
        totalInc.setLetterSpacing(-0.02f);
        tdIncCol.addView(totalInc,lp(-1,-2));
        topRow.addView(tdIncCol,lpw(1));
        // v16.18 (owner 2026-12-26): each half column is tappable -
        // 今日支出 opens today's expense detail, 今日收入 today's
        // income detail (same glass dialog as category detail).
        tdCol.setClickable(true); tdCol.setContentDescription("查看今日支出详情");
        pressAnim(tdCol);
        tdCol.setOnClickListener(v->{hapticTick();showTodayDetail(0);});
        tdIncCol.setClickable(true); tdIncCol.setContentDescription("查看今日收入详情");
        pressAnim(tdIncCol);
        tdIncCol.setOnClickListener(v->{hapticTick();showTodayDetail(1);});
        sc.addView(topRow,lp(-1,-2));
        // v15.8: no count-up - numbers morphing during scroll/
        // switch/dialog zoom read as double text.
        addCard(page,sc,20);
        // v16.17 (owner 2026-12-26): 本月分类支出/收入 sections
        // removed from 明细; 分析页构成 keeps them.
        // List
        page.addView(section("流水"));
        page.addView(tv("点按可修改，长按抖动删除或拖拽排序",12,SUB,false));
        Cursor c=db.rawQuery("SELECT id,amount,category,note,date,type,time,account,tags FROM records WHERE date LIKE ? AND ledger=? ORDER BY "+ORDER_MANUAL,new String[]{m+"%",ledger()});
        String lastDay=""; boolean empty=true;
        while(c.moveToNext()){empty=false;
            long id=c.getLong(0);double amt=c.getDouble(1);String cat=c.getString(2),note=c.getString(3),date=c.getString(4);int type=c.getInt(5);String time=c.getString(6);
            if(!date.equals(lastDay)){lastDay=date;
                double dayExp=sum("SELECT COALESCE(SUM(amount),0) FROM records WHERE type=0 AND date=? AND ledger=?",date,ledger());
                double dayInc=sum("SELECT COALESCE(SUM(amount),0) FROM records WHERE type=1 AND date=? AND ledger=?",date,ledger());
                LinearLayout dh=new LinearLayout(this); dh.setPadding(dp(2),dp(18),dp(2),dp(8));
                dh.addView(tv(dayLabel(date),14,SUB,true),lpw(1));
                dh.addView(tv("支出 "+money(dayExp)+(dayInc>0?" · 收入 "+money(dayInc):""),12,SUB,false));
                page.addView(dh);
            }
            View r=recordRow(id,amt,cat,note,date,type,time,c.getString(7),c.getString(8),true,null);
            // bottomMargin 1 + the wrap's 7dp badge inset = old 8dp gap.
            LinearLayout.LayoutParams rp=lp(-1,-2); rp.bottomMargin=dp(1); page.addView(r,rp);
        }
        c.close();
        if(empty){TextView e=tv("暂无记录",14,SUB,false);e.setGravity(Gravity.CENTER);e.setPadding(0,dp(24),0,0);page.addView(e);}
    }
    void miniStat(LinearLayout row,String label,String val,int color){
        LinearLayout c=new LinearLayout(this);c.setOrientation(LinearLayout.VERTICAL);
        c.addView(tv(label,13,lightSummary()?SUB:0xFFD8DEEB,false)); TextView v=tv(val,19,color,true); v.setSingleLine(true); c.addView(v);
        row.addView(c,lpw(1));
    }
    // v16.6: refined capsule proportion bar （分类支出/构成/预算/详情共用）.
    // The old bar was a full-width fill view scaleX()-squashed to the
    // fraction, so its corner radius was elliptically squeezed and a
    // 1.5% fill rendered as a hard little square block. This draws the
    // track and fill directly: both fully round-headed (radius = half
    // the bar height), the fill inset by a hairline so the track rim
    // reads as a fine border, and a tiny fraction still shows a round
    // dot instead of a square. Gradient fill + top sheen + hairline
    // strokes, all anti-aliased round-rects (no clip/blur facets).
    class ProportionBarView extends View{
        final float frac; final int color;
        final Paint fp=new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint sp=new Paint(Paint.ANTI_ALIAS_FLAG);
        final RectF rf=new RectF();
        ProportionBarView(double frac,int color){
            super(MainActivity.this);
            this.frac=(float)Math.max(0,Math.min(1,frac));
            this.color=color;
            sp.setStyle(Paint.Style.STROKE);
        }
        protected void onDraw(Canvas c){
            float w=getWidth(),h=getHeight();
            if(w<=0||h<=0)return;
            float r=h/2f;
            // Track: pale glass fill, brighter at the top.
            int trackTop=alphaC(mixC(tintC(0.82f),0xFFFFFFFF,0.45f),0x99);
            int trackBot=alphaC(mixC(tintC(0.82f),0xFFFFFFFF,0.15f),0x66);
            rf.set(0.5f,0.5f,w-0.5f,h-0.5f);
            // v16.66: proportion track+fill = liquid glass.
            boolean liquid=false;
            if(android.os.Build.VERSION.SDK_INT>=33){
                try{liquid=LiquidGlass.drawSurface(c,fp,rf,r,
                    trackTop,mixC(tintC(0.82f),0xFFFFFFFF,0.30f),trackBot,
                    0.55f,false,false,1f,
                    tintC(0.93f),tintC(0.84f),accent(),clash(),dp(1));}
                catch(Throwable t){liquid=false;}
                fp.setColor(0xFFFFFFFF);fp.setShader(null);
            }
            if(!liquid){
            fp.setShader(new LinearGradient(0,0,0,h,
                new int[]{trackTop,trackBot},null,Shader.TileMode.CLAMP));
            c.drawRoundRect(rf,r,r,fp);
            fp.setShader(null);
            }
            // Track rim: hairline, light fading toward the bottom.
            float sw=Math.max(1f,dp(1)*0.75f);
            sp.setStrokeWidth(sw);
            sp.setShader(new LinearGradient(0,0,0,h,
                new int[]{0xBFFFFFFF,0x59FFFFFF},null,Shader.TileMode.CLAMP));
            rf.set(sw/2f,sw/2f,w-sw/2f,h-sw/2f);
            c.drawRoundRect(rf,r,r,sp);
            sp.setShader(null);
            if(frac<=0f)return;
            // Fill: inset hairline inside the track, fully round head;
            // minimum width = fill height so tiny shares stay a dot.
            float inset=Math.max(1f,dp(1)*0.9f);
            float fh=h-inset*2f, fr=fh/2f;
            float fw=Math.max(fh,(w-inset*2f)*frac);
            fw=Math.min(fw,w-inset*2f);
            int cHi=mixC(color,0xFFFFFFFF,0.28f);
            int cLo=mixC(color,0xFF000000,0.14f);
            rf.set(inset,inset,inset+fw,inset+fh);
            boolean liquidFill=false;
            if(liquid){
                try{liquidFill=LiquidGlass.drawSurface(c,fp,rf,fr,
                    cHi,color,cLo,1f,false,false,1f,
                    tintC(0.93f),tintC(0.84f),accent(),clash(),dp(1));}
                catch(Throwable t){liquidFill=false;}
                fp.setColor(0xFFFFFFFF);fp.setShader(null);
            }
            if(!liquidFill){
            fp.setShader(new LinearGradient(inset,0,inset+fw,0,
                new int[]{cHi,color,cLo},new float[]{0f,0.55f,1f},
                Shader.TileMode.CLAMP));
            c.drawRoundRect(rf,fr,fr,fp);
            // Top sheen on the fill (gradient only, never a drawn line).
            fp.setShader(new LinearGradient(0,inset,0,inset+fh,
                new int[]{0x4DFFFFFF,0x14FFFFFF,0x00FFFFFF},
                new float[]{0f,0.45f,1f},Shader.TileMode.CLAMP));
            c.drawRoundRect(rf,fr,fr,fp);
            fp.setShader(null);
            }
            // Fill edge: fine darker hairline so the capsule end is crisp.
            float fsw=Math.max(1f,dp(1)*0.6f);
            sp.setStrokeWidth(fsw);
            sp.setColor(alphaC(mixC(color,0xFF000000,0.30f),0x40));
            rf.set(inset+fsw/2f,inset+fsw/2f,
                   inset+fw-fsw/2f,inset+fh-fsw/2f);
            c.drawRoundRect(rf,fr,fr,sp);
        }
    }
    View catBarRow(String icon,String name,double s,double total,int color){
        return catBarRow(icon,name,s,total,color,null);
    }
    View catBarRow(String icon,String name,double s,double total,int color,Runnable onClick){
        LinearLayout r=new LinearLayout(this);r.setGravity(Gravity.CENTER_VERTICAL);r.setPadding(0,dp(8),0,dp(8));
        View ic=iconView(icon,20,true); // left icon: no border/frame/background
        r.addView(ic,lp(dp(40),dp(40)));
        LinearLayout mid=new LinearLayout(this);mid.setOrientation(LinearLayout.VERTICAL);mid.setPadding(dp(12),0,0,0);
        LinearLayout top=new LinearLayout(this);
        top.addView(tv(name,15,INK,true),lpw(1));
        top.addView(tv(money(s)+"  "+pctStr(total>0?s/total:0),13,SUB,false));
        mid.addView(top);
        double frac=total>0?s/total:0;
        ProportionBarView bar=new ProportionBarView(frac,color);
        LinearLayout.LayoutParams bp=lp(-1,dp(8));bp.topMargin=dp(7);mid.addView(bar,bp);
        r.addView(mid,lpw(1));
        if(onClick!=null){r.setOnClickListener(v->onClick.run());pressAnim(r);}
        return r;
    }
    String iconOf(String cat,int type){
        cat=normCat(cat);
        // Legacy 微信/支付宝 income categories keep their brand icons.
        if("微信".equals(cat))return "__wechat__";
        if("支付宝".equals(cat))return "__alipay__";
        String[] cats=type==1?IN_CATS:CATS, icons=type==1?IN_ICONS:ICONS;
        for(int i=0;i<cats.length;i++)if(cats[i].equals(cat))return icons[i];
        if("红包".equals(cat)||"转账红包".equals(cat))return "__line_red__"; return type==1?"__line_star__":"__line_list__";
    }
    int colorOf(String cat,int type){
        cat=normCat(cat);
        if("微信".equals(cat))return GREEN;
        if("支付宝".equals(cat))return BLUE;
        String[] cats=type==1?IN_CATS:CATS; int[] cols=type==1?IN_COLORS:COLORS;
        for(int i=0;i<cats.length;i++)if(cats[i].equals(cat))return cols[i];
        if("红包".equals(cat)||"转账红包".equals(cat))return RED;
        int[] fallback={0xFF30D158,0xFFBF5AF2,0xFFFF9F0A,0xFF2E8FE8,0xFF98989D,0xFFE84A5F};
        return fallback[Math.abs(cat==null?0:cat.hashCode())%fallback.length];
    }
    // Group by the categories actually present in the records, NOT only
    // the current category list: older records may use legacy categories
    // (e.g. 其他收入 / 红包 from before the category list changed), and
    // looping only over CATS/IN_CATS made 收入构成 claim "还没有收入数据"
    // while the overview clearly showed income. Returns [category,sum]
    // rows, largest first.
    ArrayList<Object[]> groupedCats(int type,String where,String...args){
        ArrayList<Object[]> out=new ArrayList<>();
        String[] all=new String[args.length+1]; all[0]=ledger();
        System.arraycopy(args,0,all,1,args.length);
        Cursor c=db.rawQuery("SELECT category,COALESCE(SUM(amount),0) s FROM records WHERE type="+type
            +" AND ledger=? AND "+where+" GROUP BY category HAVING s>0 ORDER BY s DESC",all);
        // Merge legacy names (微信收入) into current ones (微信) in case any
        // un-migrated rows remain, so they never split into two entries.
        java.util.LinkedHashMap<String,Double> merged=new java.util.LinkedHashMap<>();
        while(c.moveToNext()){
            String name=displayCat(c.getString(0),type); // v16.14: 红包+转账红包 merge
            Double prev=merged.get(name);
            merged.put(name,(prev==null?0:prev)+c.getDouble(1));
        }
        c.close();
        for(java.util.Map.Entry<String,Double> e:merged.entrySet())
            out.add(new Object[]{e.getKey(),e.getValue()});
        Collections.sort(out,(a,b)->Double.compare((Double)b[1],(Double)a[1]));
        return out;
    }
    // v16.4 drag-lift shadow, fourth attempt. Diagnosis of why
    // v16.3 still showed a rectangular grey plate on the owner's
    // phone: the shadow was a child view of the row wrap, grown
    // 24dp beyond the wrap on every side, but (a) enterJiggle puts
    // a HARDWARE layer on the wrap, and a layer is rasterised at
    // exactly the wrap bounds, and (b) every ancestor list/page/
    // ScrollView has clipChildren=true, which clips each child to
    // its own bounds. So the feathered arc bitmap was sliced at
    // the wrap rectangle on all four sides = offset rectangular
    // plate with straight edges, exactly his video. The bitmap
    // itself was fine; it never got to draw outside the wrap.
    // Fix: draw the shadow in an OVERLAY view attached to the
    // window root (activity decor, or the dialog decor for rows
    // inside 分类详情), above all lists, so no ancestor clip and
    // no row hardware layer can slice it. The canvas is clipped
    // OUT of the card's own rounded rect, so the shadow only ever
    // shows outside the card silhouette (never through/over the
    // card body), and the silhouette is the card's exact 23dp
    // arc, pre-rendered + box-blurred into a bitmap (no elevation,
    // no BlurMaskFilter - both rendered rectangular on his phone).
    // Physical lift: lift 0->1 shadow grows, spreads, drops
    // further below and lightens; landing reverses, then removed.
    class DragShadowOverlay extends View{
        final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
        final RectF dst=new RectF(), cardRect=new RectF();
        final Path cardPath=new Path();
        final int[] loc=new int[2], oloc=new int[2];
        float lift=0f; View wrap=null, inner=null;
        Bitmap bmp=null; int bmpW=0,bmpH=0;
        DragShadowOverlay(){super(MainActivity.this);
            setClickable(false); setFocusable(false); setElevation(0);}
        void boxBlurAlpha(int[] px,int w,int h,int radius){
            if(radius<1)return;
            int[] a=new int[w*h], t=new int[w*h];
            for(int i=0;i<px.length;i++)a[i]=(px[i]>>>24)&0xFF;
            for(int pass=0;pass<3;pass++){
                for(int y=0;y<h;y++){
                    int row=y*w, sum=0;
                    for(int x=-radius;x<=radius;x++)
                        sum+=a[row+Math.max(0,Math.min(w-1,x))];
                    for(int x=0;x<w;x++){
                        t[row+x]=sum/(2*radius+1);
                        int out=Math.max(0,x-radius), in=Math.min(w-1,x+radius+1);
                        sum+=a[row+in]-a[row+out];
                    }
                }
                for(int x=0;x<w;x++){
                    int sum=0;
                    for(int y=-radius;y<=radius;y++)
                        sum+=t[Math.max(0,Math.min(h-1,y))*w+x];
                    for(int y=0;y<h;y++){
                        a[y*w+x]=sum/(2*radius+1);
                        int out=Math.max(0,y-radius), in=Math.min(h-1,y+radius+1);
                        sum+=t[in*w+x]-t[out*w+x];
                    }
                }
            }
            for(int i=0;i<px.length;i++)px[i]=(a[i]<<24)|0x16223E;
        }
        // Bitmap covers card rect + 30dp pad on every side; the
        // rounded rect inside is the card silhouette expanded 5dp
        // with radius 23+5dp, blurred ~10dp: an arc feather ring.
        Bitmap ensureBitmap(int cardW,int cardH){
            if(bmp!=null&&bmpW==cardW&&bmpH==cardH)return bmp;
            if(bmp!=null){bmp.recycle();bmp=null;}
            float sc=0.5f;
            int pad=dp(30);
            int w=Math.max(2,(int)((cardW+2*pad)*sc));
            int h=Math.max(2,(int)((cardH+2*pad)*sc));
            Bitmap b=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
            Canvas c=new Canvas(b);
            Paint sp=new Paint(Paint.ANTI_ALIAS_FLAG);
            sp.setColor(0xFF000000);
            float e=dp(5)*sc, pp=pad*sc;
            RectF rf=new RectF(pp-e,pp-e,w-pp+e,h-pp+e);
            float rad=(dp(23)+dp(5))*sc;
            c.drawRoundRect(rf,rad,rad,sp);
            int[] px=new int[w*h];
            b.getPixels(px,0,w,0,0,w,h);
            boxBlurAlpha(px,w,h,Math.max(2,(int)(dp(10)*sc)));
            b.setPixels(px,0,w,0,0,w,h);
            bmp=b; bmpW=cardW; bmpH=cardH;
            return bmp;
        }
        protected void onDraw(Canvas c){
            if(wrap==null||inner==null||lift<=0.01f)return;
            if(!wrap.isAttachedToWindow())return;
            float scale=wrap.getScaleX();
            int cardW=Math.round(inner.getWidth()*scale);
            int cardH=Math.round(inner.getHeight()*scale);
            if(cardW<=0||cardH<=0)return;
            wrap.getLocationInWindow(loc);
            getLocationInWindow(oloc);
            // Card centre in overlay coords (wrap pivot = centre).
            float cx=loc[0]-oloc[0]+wrap.getWidth()/2f
                +(inner.getLeft()+inner.getWidth()/2f-wrap.getWidth()/2f)*scale;
            float cy=loc[1]-oloc[1]+wrap.getHeight()/2f
                +(inner.getTop()+inner.getHeight()/2f-wrap.getHeight()/2f)*scale;
            cardRect.set(cx-cardW/2f,cy-cardH/2f,cx+cardW/2f,cy+cardH/2f);
            Bitmap bm=ensureBitmap(cardW,cardH);
            float pad=dp(30), grow=dp(7)*lift;
            float offsetY=dp(3f+8f*lift);
            dst.set(cardRect.left-pad-grow,cardRect.top-pad-grow+offsetY,
                    cardRect.right+pad+grow,cardRect.bottom+pad+grow+offsetY);
            int alpha=(int)(lift*(0x4A-0x18*lift));
            p.setAlpha(alpha);
            c.save();
            cardPath.reset();
            float r=dp(23)*scale;
            cardPath.addRoundRect(cardRect,r,r,Path.Direction.CW);
            c.clipOutPath(cardPath);
            c.drawBitmap(bm,null,dst,p);
            c.restore();
            // Follow the card every frame while dragging/landing.
            postInvalidateOnAnimation();
        }
    }
    DragShadowOverlay dragShadowOverlay=null;
    RowMeta dragShadowMeta=null;
    void showDragShadow(RowMeta meta,View wrap){
        if(meta==null||wrap==null||meta.inner==null)return;
        if(dragShadowOverlay!=null&&dragShadowMeta==meta
           &&dragShadowOverlay.getParent()!=null)return;
        removeDragShadow();
        DragShadowOverlay ov=new DragShadowOverlay();
        ov.wrap=wrap; ov.inner=meta.inner;
        View root=wrap.getRootView();
        if(root instanceof ViewGroup){
            ((ViewGroup)root).addView(ov,new FrameLayout.LayoutParams(-1,-1));
            ov.bringToFront();
        }
        dragShadowOverlay=ov; dragShadowMeta=meta;
    }
    void removeDragShadow(){
        if(dragShadowOverlay!=null){
            if(dragShadowOverlay.getParent() instanceof ViewGroup)
                ((ViewGroup)dragShadowOverlay.getParent())
                    .removeView(dragShadowOverlay);
            dragShadowOverlay.wrap=null; dragShadowOverlay.inner=null;
            dragShadowOverlay=null; dragShadowMeta=null;
        }
    }
    // Animate the overlay shadow lift (physical rise/settle).
    void animateShadowLift(final RowMeta meta,View wrap,float to,long dur){
        if(meta==null)return;
        if(meta.shadowAnim!=null)meta.shadowAnim.cancel();
        if(to>0f)showDragShadow(meta,wrap);
        if(dragShadowOverlay==null||dragShadowMeta!=meta)return;
        final DragShadowOverlay ov=dragShadowOverlay;
        ValueAnimator a=ValueAnimator.ofFloat(ov.lift,to);
        a.setDuration(dur);
        a.setInterpolator(new DecelerateInterpolator(1.4f));
        a.addUpdateListener(an->{
            ov.lift=(Float)an.getAnimatedValue();
            ov.postInvalidateOnAnimation();});
        if(to<=0f)a.addListener(new AnimatorListenerAdapter(){
            public void onAnimationEnd(Animator an){
                if(dragShadowOverlay==ov)removeDragShadow();}});
        meta.shadowAnim=a; a.start();
    }
    void clearShadow(final RowMeta meta){
        if(meta==null)return;
        if(meta.shadowAnim!=null){meta.shadowAnim.cancel();meta.shadowAnim=null;}
        if(dragShadowMeta==meta)removeDragShadow();
        if(meta.inner!=null)meta.inner.setElevation(0);
    }
    View recordRow(final long id,double amt,String cat,String note,String date,int type,String time,String account,String tags){
        return recordRow(id,amt,cat,note,date,type,time,account,tags,false,null);
    }
    // Every place a record can be deleted uses the same iOS jiggle mode
    // (owner 2026-12-26: 所有删除界面都做成抖动效果): 明细 / 查询 /
    // 分析日历当天账单 / 分类详情弹窗. Long-press -> all cards in view
    // wobble small-and-fast with a red × badge; tap × -> glass confirm.
    // draggable=true on home 流水 and calendar day bills, where a long-press drag
    // reorders records within their day (persisted via sort_order).
    // afterDelete lets dialog/calendar rows clean up their own container;
    // null means the default refreshAll().
    View recordRow(final long id,double amt,String cat,String note,String date,int type,String time,String account,String tags,final boolean draggable,final Runnable afterDelete){
        return recordRow(id,amt,cat,note,date,type,time,account,tags,draggable,afterDelete,null);
    }
    // v16.19 (owner 2026-12-26): income detail rows swap their left
    // icon by account-chip state - 全部收入 shows each bill's ACCOUNT
    // icon, a chosen account shows the income-CATEGORY icon instead.
    // iconOverride forces the initial icon; setRecordRowIcon swaps it
    // in place when the chip selection changes.
    void setRecordRowIcon(View rowWrap,String icon){
        if(rowWrap==null||!(rowWrap.getTag() instanceof RowMeta))return;
        View inner=((RowMeta)rowWrap.getTag()).inner;
        if(!(inner instanceof LinearLayout))return;
        LinearLayout card=(LinearLayout)inner;
        if(card.getChildCount()==0)return;
        card.removeViewAt(0);
        card.addView(iconView(icon,22,true),0,lp(dp(46),dp(46)));
    }
    // v16.20 (owner 2026-12-26): detail rows under a chosen account
    // chip drop the repeated account name from the sub-line (chip
    // already says 微信); under 全部收入/全部支出 it stays.
    String recordSubText(String note,String time,String account){
        StringBuilder sb=new StringBuilder();
        if(note!=null&&!note.isEmpty())sb.append(note);
        // v17.75: time in right column under date
        if(account!=null&&!account.isEmpty()){if(sb.length()>0)sb.append(" · ");sb.append(accountDisplay(account));}
        return sb.toString();
    }
    void setRecordRowSub(View rowWrap,String sub){
        if(rowWrap==null||!(rowWrap.getTag() instanceof RowMeta))return;
        View inner=((RowMeta)rowWrap.getTag()).inner;
        if(!(inner instanceof LinearLayout))return;
        LinearLayout card=(LinearLayout)inner;
        if(card.getChildCount()<2||!(card.getChildAt(1) instanceof LinearLayout))return;
        LinearLayout mid=(LinearLayout)card.getChildAt(1);
        TextView st;
        if(mid.getChildCount()>=2&&mid.getChildAt(1) instanceof TextView)st=(TextView)mid.getChildAt(1);
        else{st=tv("",12,SUB,false);mid.addView(st,1);}
        st.setText(sub==null?"":sub);
        st.setVisibility(sub==null||sub.isEmpty()?View.GONE:View.VISIBLE);
    }
    View recordRow(final long id,double amt,String cat,String note,String date,int type,String time,String account,String tags,final boolean draggable,final Runnable afterDelete,String iconOverride){
        cat=normCat(cat);
        LinearLayout r=new LinearLayout(this);r.setGravity(Gravity.CENTER_VERTICAL);
        // v16.34: uniform glass-scatter fill, no gradient
        // (owner: 左边有颜色右边没颜色，不好看).
        r.setBackground(glass(24).asCard().asRowGrad());r.setPadding(dp(14),dp(12),dp(16),dp(12));r.setElevation(0);
        String icn=iconOverride!=null?iconOverride:iconOf(cat,type); View ic=iconView(icn,22,true); // left icon: no border/frame/background
        r.addView(ic,lp(dp(46),dp(46)));
        LinearLayout mid=new LinearLayout(this);mid.setOrientation(LinearLayout.VERTICAL);mid.setPadding(dp(13),0,dp(8),0);
        mid.addView(tv(cat,16,INK,true));
        String sub=recordSubText(note,time,account);
        if(!sub.isEmpty())mid.addView(tv(sub,12,SUB,false));
        r.addView(mid,lpw(1));
        LinearLayout right=new LinearLayout(this);right.setOrientation(LinearLayout.VERTICAL);right.setGravity(Gravity.END);
        TextView av=tv((type==1?"+":"-")+money(amt),16,type==1?GREEN:INK,true);av.setGravity(Gravity.END);right.addView(av);
        TextView dv=tv(date,11,SUB,false);dv.setGravity(Gravity.END);right.addView(dv);
        if(time!=null&&!time.isEmpty()&&!"00:00".equals(time)){TextView tmv=tv(time,11,SUB,false);tmv.setGravity(Gravity.END);right.addView(tmv);}
        r.addView(right);
        final Object[] rec={id,amt,cat,note,date,type,time,account,tags};
        // Wrap so the red × badge can sit on the top-right corner
        // (mostly outside the card, like iOS) without covering the amount.
        // v15.5: the card is inset 7dp top INSIDE the wrap and the
        // badge sits at the wrap's own top-right corner with NO overflow
        // v16.72 (owner 2026-12-26: 流水记录没有居中,偏左了): the old
        // 7dp inset was ALL on the right, so the visible card sat 7dp
        // left of centre (left gap = page padding, right gap = padding
        // +7). Split the same 7dp evenly left/right: card width and
        // height unchanged, now centred with equal gaps. The badge
        // still lives fully inside the wrap's top-right corner.
        // translation, so the whole badge lives inside the row bounds.
        // The old +6/-6dp overflow got sliced by clipToPadding parents
        // (category dialog list) and page/card edges (owner screenshots
        // 2026-12-26: 红叉只露一半). Jiggle rotation (~3dp at the corner)
        // and drag scale (1.03) spill only into the row margins / page
        // padding every list keeps around rows, never past a clip edge.
        FrameLayout wrap=new FrameLayout(this);
        wrap.setClipChildren(false); wrap.setClipToPadding(false);
        // Own soft rounded shadow for drag lift. Do NOT use elevation/Z
        // shadow here: the wrap has no background, so Android casts a
        // RECTANGULAR shadow that shows through the translucent glass
        // card as a white rectangle band while dragging (owner video).
        // v16.4: NO shadow child inside the wrap - the wrap's
        // hardware layer and ancestors' clipChildren sliced the
        // grown shadow view into a rectangle. The drag shadow is
        // drawn by DragShadowOverlay on the window root instead.
        FrameLayout.LayoutParams cardLp=new FrameLayout.LayoutParams(-1,-2);
        int badgeInset=dp(7);
        cardLp.topMargin=badgeInset;
        cardLp.leftMargin=badgeInset/2;
        cardLp.rightMargin=badgeInset-badgeInset/2;
        wrap.addView(r,cardLp);
        TextView badge=tv("×",15,Color.WHITE,true);
        badge.setGravity(Gravity.CENTER);
        badge.setIncludeFontPadding(false);
        badge.setPadding(0,0,0,dp(2));
        // v16.66: delete badge = liquid-glass disc (white rim
        // comes from the glass edge, fully visible red x).
        badge.setBackground(glassTintDeep(0xFFC40000,60)); // v16.98 deeper red, opaque
        badge.setElevation(0); // no cast shadow in delete mode
        badge.setContentDescription("删除这条记录");
        FrameLayout.LayoutParams bp=new FrameLayout.LayoutParams(dp(22),dp(22),Gravity.TOP|Gravity.END);
        wrap.addView(badge,bp);
        // No overflow translation (v15.5): badge corner == wrap corner.
        // Always start hidden: badges only appear for rows inside the
        // active jiggle scope (enterJiggle/syncJiggleBadges). Rows built
        // while a stale jiggle mode lingered on another surface used to
        // be born with the red × showing and no wobble (owner bug).
        badge.setVisibility(View.GONE);
        final RowMeta meta=new RowMeta(id,date,
            (float)((id*0.6180339887)%1.0)*6.2831855f,draggable,afterDelete);
        meta.inner=r; meta.wrap=wrap;
        wrap.setTag(meta);
        // No haptic here: the single pulse already fired on entering
        // jiggle mode; confirming the delete pulses once more.
        badge.setOnClickListener(v->confirmDeleteJiggle(meta));
        jiggleCards.add(wrap); jiggleBadges.add(badge);
        wrap.setOnClickListener(v->{
            if(System.currentTimeMillis()<suppressClickUntil)return;
            if(jiggleMode){exitJiggle();return;}
            if(meta.beforeEdit!=null)meta.beforeEdit.run();
            showAdd(rec,meta.onEditChanged);});
        wrap.setOnLongClickListener(v->{
            // Always (re-)enter: if a stale jiggle mode from another
            // surface is lingering, enterJiggle restarts it here so the
            // long-press visibly wobbles instead of doing nothing.
            enterJiggle(wrap);
            return true;});
        // Touch handling: liquid press bulge when idle; in jiggle mode a
        // drag lifts the card (slight scale-up + rounded shadow), follows
        // the finger, siblings slide aside, release drops it elastically.
        wrap.setOnTouchListener((view,e)->{
            switch(e.getActionMasked()){
                case MotionEvent.ACTION_DOWN:
                    dragCandidate=view; dragDownRawY=e.getRawY();
                    dragLastRawY=e.getRawY(); dragComp=0;
                    // In jiggle mode claim the whole gesture immediately:
                    // otherwise the ScrollView intercepts the first MOVE
                    // past touch slop (before our drag threshold fires),
                    // the card gets ACTION_CANCEL and never follows the
                    // finger while the page scrolls instead.
                    if(jiggleMode&&meta.draggable&&view.getParent()!=null)
                        view.getParent().requestDisallowInterceptTouchEvent(true);
                    // v15.3: NO press bulge on record rows. The old
                    // 1.02x0.97 squash + release jelly kept running
                    // after the ScrollView intercepted the gesture, so
                    // the translucent card scaled over neighbours
                    // while the list scrolled = cards overlapping with
                    // double text (弹窗内滚动/明细流水 videos).
                    return false;
                case MotionEvent.ACTION_MOVE:
                    dragLastRawY=e.getRawY();
                    if(jiggleMode&&meta.draggable&&dragCandidate==view){
                        if(!dragging&&Math.abs(e.getRawY()-dragDownRawY)>dp(4))
                            startDrag(view);
                        if(dragging){updateDragPosition();return true;}
                    }
                    return false;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if(dragging&&dragView==view){endDrag(e.getActionMasked()==MotionEvent.ACTION_CANCEL);return true;}
                    if(view.getParent()!=null)
                        view.getParent().requestDisallowInterceptTouchEvent(false);
                    dragCandidate=null;
                    if(!jiggleMode&&!dragging){
                        // Instant reset, no jelly: scroll-intercept
                        // CANCEL must leave the row exactly at rest.
                        view.animate().cancel();
                        view.setScaleX(1f);view.setScaleY(1f);view.setAlpha(1f);
                    }
                    return false;
            }
            return false;});
        return wrap;
    }
    // ---------- iOS-style jiggle delete mode ----------
    void pruneJiggle(){
        for(int i=jiggleCards.size()-1;i>=0;i--){
            View card=jiggleCards.get(i);
            if(card.isAttachedToWindow()){
                if(card.getTag() instanceof RowMeta)
                    ((RowMeta)card.getTag()).seenAttached=true;
            }else if(card.getTag() instanceof RowMeta
                    &&((RowMeta)card.getTag()).seenAttached){
                // Only rows that WERE on screen and then left are stale.
                // Rows built inside a not-yet-shown dialog are unattached
                // too, and pruning them here was the bug: the animator
                // (already running from the page) deleted the category
                // dialog's rows from the list before show(), so their
                // red × badges showed but nothing ever rotated them.
                jiggleCards.remove(i); jiggleBadges.remove(i);
            }
        }
    }
    boolean isDescendant(View v,View scope){
        for(View cur=v;cur!=null;cur=cur.getParent() instanceof View?(View)cur.getParent():null)
            if(cur==scope)return true;
        return false;
    }
    boolean inJiggleScope(View card){
        return jiggleScope!=null&&isDescendant(card,jiggleScope);
    }
    // Badges show ONLY on rows inside the active scope (the page or the
    // category dialog that long-press started in). Synced every animator
    // frame too, so rows rebuilt by refreshAll() mid-jiggle pick the
    // badge up and stale badges on other surfaces are hidden.
    void syncJiggleBadges(boolean animateIn){
        for(int i=0;i<jiggleCards.size()&&i<jiggleBadges.size();i++){
            View b=jiggleBadges.get(i);
            boolean want=jiggleMode&&inJiggleScope(jiggleCards.get(i));
            if(want&&b.getVisibility()!=View.VISIBLE){
                b.setVisibility(View.VISIBLE);
                if(animateIn){
                    b.setScaleX(0.4f); b.setScaleY(0.4f); b.setAlpha(0f);
                    b.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(240)
                        .setInterpolator(new OvershootInterpolator(2.4f)).start();
                }else{b.setScaleX(1f);b.setScaleY(1f);b.setAlpha(1f);}
            }else if(!want&&b.getVisibility()==View.VISIBLE){
                b.animate().cancel();
                b.setVisibility(View.GONE);
                b.setScaleX(1f); b.setScaleY(1f); b.setAlpha(1f);
            }
        }
    }
    void enterJiggle(View src){
        RowMeta sm=src!=null&&src.getTag() instanceof RowMeta?(RowMeta)src.getTag():null;
        View srcScope=sm!=null&&sm.scope!=null?sm.scope:pages[tab];
        if(jiggleMode&&jiggleScope==srcScope){
            // Already jiggling here: just make sure badges/animator live.
            syncJiggleBadges(false); startJiggleAnimator(); return;
        }
        if(jiggleMode)exitJiggle(); // stale mode from another surface
        jiggleMode=true;
        // Exactly one vibration on entering (owner request); the wobble
        // itself never vibrates.
        haptic(22,175);
        if(src!=null){
            src.animate().cancel(); src.setScaleX(1f); src.setScaleY(1f);
            if(src.getParent()!=null)
                src.getParent().requestDisallowInterceptTouchEvent(true);
        }
        pruneJiggle();
        jiggleScope=srcScope;
        collectExtraJiggle();
        // v16.0: rasterise each wobbling card once into a hardware
        // layer; per-frame rotation is then a GPU transform instead
        // of repainting every glass card 60x/s (drag/jiggle掉帧).
        for(View c:jiggleCards)if(inJiggleScope(c))
            c.setLayerType(View.LAYER_TYPE_HARDWARE,null);
        for(View c:extraJiggle)c.setLayerType(View.LAYER_TYPE_HARDWARE,null);
        syncJiggleBadges(true);
        startJiggleAnimator();
    }
    void exitJiggle(){
        if(!jiggleMode)return;
        jiggleMode=false;
        if(dragging)endDrag(true);
        if(jiggleAnimator!=null){jiggleAnimator.cancel();jiggleAnimator=null;}
        for(View c:extraJiggle){c.setRotation(0f);
            c.setLayerType(View.LAYER_TYPE_NONE,null);}
        extraJiggle.clear();
        for(CalendarHeatView c:calendarJiggleViews)c.setJiggle(false,0);
        calendarJiggleViews.clear(); jiggleScope=null;
        // Hide EVERY badge and level every card BEFORE pruning: pruning
        // first dropped temporarily-detached rows from the list, so
        // their red × survived the exit (owner bug).
        for(int i=0;i<jiggleCards.size()&&i<jiggleBadges.size();i++){
            jiggleCards.get(i).setRotation(0f);
            jiggleCards.get(i).setLayerType(View.LAYER_TYPE_NONE,null);
            Object tg=jiggleCards.get(i).getTag();
            if(tg instanceof RowMeta){
                clearShadow((RowMeta)tg);
                if(((RowMeta)tg).inner!=null)
                    setDragPlainEdge((RowMeta)tg,false);}
            View b=jiggleBadges.get(i);
            b.animate().cancel();
            b.setVisibility(View.GONE);
            b.setScaleX(1f); b.setScaleY(1f); b.setAlpha(1f);
        }
        pruneJiggle();
    }
    // Tap on blank space inside a jiggle surface exits delete mode.
    // Non-consuming: scrolling still works, cards/buttons keep their
    // own taps (they never reach the blank-area listener as a tap on
    // the container itself... container children that consume touches
    // simply don't deliver the UP here as an unhandled tap).
    void exitJiggleOnBlankTap(final View v){
        final float[] down=new float[2]; final long[] downAt=new long[1];
        v.setOnTouchListener((view,e)->{
            if(e.getActionMasked()==MotionEvent.ACTION_DOWN){
                down[0]=e.getRawX(); down[1]=e.getRawY();
                downAt[0]=android.os.SystemClock.uptimeMillis();
            }else if(e.getActionMasked()==MotionEvent.ACTION_UP&&jiggleMode){
                float dx=e.getRawX()-down[0],dy=e.getRawY()-down[1];
                if(dx*dx+dy*dy<dp(12)*dp(12)
                   &&android.os.SystemClock.uptimeMillis()-downAt[0]<450)
                    exitJiggle();
            }
            return false;
        });
    }
    // One shared animator drives every card from a sine wave: small
    // amplitude (1.0°, v16.91 raised), high frequency (34 rad/s, ~5.4Hz, v16.90
    // unified with edit mode via jiggleRotation), phase per card -
    // the iOS home-screen jiggle. The card being dragged stays level.
    void startJiggleAnimator(){
        if(jiggleAnimator!=null&&jiggleAnimator.isRunning())return;
        if(jiggleAnimator!=null){jiggleAnimator.cancel();jiggleAnimator=null;}
        final long t0=android.os.SystemClock.uptimeMillis();
        jiggleAnimator=ValueAnimator.ofFloat(0f,1f);
        jiggleAnimator.setDuration(1000);
        jiggleAnimator.setRepeatCount(ValueAnimator.INFINITE);
        jiggleAnimator.setInterpolator(new LinearInterpolator());
        final int[] frame={0};
        jiggleAnimator.addUpdateListener(a->{
            if(!jiggleMode)return;
            if((frame[0]%30)==0)pruneJiggle();
            double t=(android.os.SystemClock.uptimeMillis()-t0)/1000.0;
            // Badge membership changes rarely; walking every card's
            // parent chain each frame was wasted main-thread work.
            if((frame[0]++%6)==0)syncJiggleBadges(false);
            for(View c:jiggleCards){
                if(c==dragView||!inJiggleScope(c)){c.setRotation(0f);continue;}
                Object tag=c.getTag();
                float phase=tag instanceof RowMeta?((RowMeta)tag).phase:0f;
                c.setRotation(jiggleRotation(t,phase));
            }
            for(View c:extraJiggle){
                if(!c.isAttachedToWindow())continue;
                float phase=(Math.abs(System.identityHashCode(c))%628)/100f;
                c.setRotation(jiggleRotation(t,phase));
            }
            // v16.92: calendar date tiles each rotate on their own
            // phase inside CalendarHeatView.onDraw (same t/amplitude).
            for(CalendarHeatView c:calendarJiggleViews)
                if(c.isAttachedToWindow())c.setJiggle(true,t);
        });
        jiggleAnimator.start();
    }
    boolean containsRecordRow(View v){
        if(v.getTag() instanceof RowMeta)return true;
        if(v instanceof ViewGroup){
            ViewGroup g=(ViewGroup)v;
            for(int i=0;i<g.getChildCount();i++)
                if(containsRecordRow(g.getChildAt(i)))return true;
        }
        return false;
    }
    // Every main component in scope wobbles: headers, summary/composition/
    // calendar cards, section titles, day headers, chips... Containers
    // that hold record rows are recursed into instead of rotated whole,
    // so nothing gets double amplitude.
    void collectExtraJiggle(){
        for(View c:extraJiggle)c.setRotation(0f);
        extraJiggle.clear();
        for(CalendarHeatView c:calendarJiggleViews)c.setJiggle(false,0);
        calendarJiggleViews.clear();
        if(jiggleScope instanceof ViewGroup)collectExtra((ViewGroup)jiggleScope);
    }
    // v16.89 (owner: 每个胶囊分别活动，而不是一个横向的胶囊
    // 一起抖动或者一个纵向胶囊一起抖动): a background-less
    // container holding 2+ capsule-like children (chip rows,
    // button rows, header nav) is recursed into so every capsule
    // wobbles on its own phase; a container WITH a background is
    // itself one card/capsule and wobbles whole.
    boolean capsuleLike(View v){
        return v instanceof Button||v.getBackground()!=null
            ||v.isClickable();
    }
    void collectExtra(ViewGroup g){
        for(int i=0;i<g.getChildCount();i++){
            View ch=g.getChildAt(i);
            if(ch.getTag() instanceof RowMeta)continue;
            // v16.92: never rotate the calendar as one block - its
            // date tiles jiggle independently inside onDraw.
            if(ch instanceof CalendarHeatView){
                calendarJiggleViews.add((CalendarHeatView)ch);continue;}
            boolean recurse=false;
            if(ch instanceof ViewGroup){
                // v16.92: always recurse into the calendar card (even
                // with no day bills / with a background) so the
                // CalendarHeatView above is reached; the card surface
                // itself stays still while tiles/rows wobble.
                if("calendarCard".equals(ch.getTag()))recurse=true;
                else if(containsRecordRow(ch))recurse=true;
                else if(ch.getBackground()==null){
                    int caps=0;
                    ViewGroup cg=(ViewGroup)ch;
                    for(int j=0;j<cg.getChildCount();j++)
                        if(capsuleLike(cg.getChildAt(j)))caps++;
                    recurse=caps>=2;
                }
            }
            if(recurse)collectExtra((ViewGroup)ch);
            else extraJiggle.add(ch);
        }
    }
    void confirmDeleteJiggle(final RowMeta meta){
        showIosConfirm("删除这条记录？","删了就找不回来了哦","删除",true,
            ()->{
                db.delete("records","id=?",new String[]{""+meta.id});
                toast("已删除");
                if(meta.afterDelete!=null)meta.afterDelete.run();
                else refreshAll();
                // Stay in jiggle mode (like iOS) so several records can be
                // deleted in a row; exit only when nothing is left.
                if(count("SELECT COUNT(*) FROM records WHERE ledger=?",ledger())==0)
                    exitJiggle();
                else{collectExtraJiggle();syncJiggleBadges(false);startJiggleAnimator();}
            },
            ()->exitJiggle());
    }
    // ---------- Drag to reorder (home 流水, within one day) ----------
    // v16.5: while lifted, the card keeps its normal translucent
    // fill (the v16.4 overlay shadow is clipped OUT of the card
    // silhouette, so it cannot show through the body and the old
    // forced-opaque fill is gone - that opaque whitening plus the
    // rim/sheen read as a bright white frame, owner video). The
    // rim stroke and top sheen are switched off instead: shadow
    // only, plain edge. Restored on landing / exiting jiggle.
    void setDragPlainEdge(RowMeta meta,boolean plain){
        if(meta==null||meta.inner==null)return;
        Drawable bg=meta.inner.getBackground();
        if(!(bg instanceof GlassDrawable))return;
        final GlassDrawable gd=(GlassDrawable)bg;
        gd.plainEdge=plain;
        gd.opaque=false;
        // v16.47: fade rim/sheen instead of flipping in one
        // frame (landing flash - 卡片突然亮一下). Lift fades
        // out 200ms; landing fades back in over the same
        // 300ms as the settle + shadow retract, so the card
        // arrives already matching its resting colours.
        if(meta.edgeAnim!=null)meta.edgeAnim.cancel();
        float to=plain?0f:1f;
        if(Math.abs(gd.edgeFade-to)<0.01f){gd.edgeFade=to;meta.inner.invalidate();return;}
        ValueAnimator a=ValueAnimator.ofFloat(gd.edgeFade,to);
        a.setDuration(plain?200:300);
        a.setInterpolator(new DecelerateInterpolator(1.4f));
        a.addUpdateListener(an->{
            gd.edgeFade=(Float)an.getAnimatedValue();
            meta.inner.invalidate();});
        meta.edgeAnim=a; a.start();
    }
    void startDrag(View view){
        if(!(view.getParent() instanceof LinearLayout))return;
        RowMeta meta=(RowMeta)view.getTag();
        dragging=true; dragView=view;
        dragStartTop=view.getTop();
        LinearLayout parent=(LinearLayout)view.getParent();
        parent.requestDisallowInterceptTouchEvent(true);
        dragSiblings.clear();
        for(int i=0;i<parent.getChildCount();i++){
            View ch=parent.getChildAt(i);
            if(ch.getTag() instanceof RowMeta){
                RowMeta m=(RowMeta)ch.getTag();
                if(m.draggable&&meta.date.equals(m.date))dragSiblings.add(ch);
            }
        }
        dragOldIdx=dragSiblings.indexOf(view);
        dragNewIdx=dragOldIdx;
        // Fresh spring state for every sibling, starting from wherever
        // it visually sits right now (usually translation 0, scale 1).
        dragSibState.clear(); dragSibTarget.clear();
        for(View sib:dragSiblings){
            if(sib==view)continue;
            sib.animate().cancel();
            dragSibState.put(sib,new float[]{sib.getTranslationY(),0f,0f,0f});
            dragSibTarget.put(sib,new float[]{0f,0f});
        }
        // Lift:微微放大 + floating rounded shadow, above siblings.
        // NOTE: do NOT call bringToFront() here - inside a LinearLayout
        // it reorders the child to the end, so the card's layout top
        // jumps to the bottom of the list and it stops tracking the
        // finger (v9.3 bug). Z elevation raises it visually only.
        view.setZ(dp(24));
        // Z only for drawing order: kill Android's own shadow (rectangular
        // outline of the background-less wrap = white rectangle inside
        // the translucent card). Our rounded dragShadow does the lift.
        if(android.os.Build.VERSION.SDK_INT>=28){
            view.setOutlineAmbientShadowColor(Color.TRANSPARENT);
            view.setOutlineSpotShadowColor(Color.TRANSPARENT);
        }
        view.setRotation(0f);
        // v16.47: keep the jiggle hardware layer for the whole
        // drag+landing. Toggling NONE here and HARDWARE back
        // at landing end re-rasterised the translucent card
        // in one frame = part of the 落位突然亮一下 flash.
        view.animate().cancel();
        view.animate().scaleX(1.02f).scaleY(1.02f).setDuration(170)
            .setInterpolator(new DecelerateInterpolator(1.4f)).start();
        // Drag shadow: v16.4 top-overlay arc bitmap (see
        // DragShadowOverlay). System elevation is NOT used - on
        // the owner's phone it projected as a rectangle. v16.5:
        // no opaque fill, no white rim/sheen while lifted - the
        // shadow alone carries the lift; restored on landing.
        if(meta.inner!=null){
            setDragPlainEdge(meta,true);
            meta.inner.setElevation(0);
        }
        animateShadowLift(meta,view,1f,240);
        // Snap to the finger right away (1:1 from the DOWN point) so
        // there is no dead zone between threshold and first MOVE.
        updateDragPosition();
        dragHandler.removeCallbacks(dragAutoScroll);
        dragHandler.postDelayed(dragAutoScroll,16);
        dragHandler.removeCallbacks(dragPhysics);
        dragHandler.postDelayed(dragPhysics,16);
    }
    void updateDragPosition(){
        if(!dragging||dragView==null)return;
        float ty=(dragLastRawY-dragDownRawY)+dragComp;
        dragView.setTranslationY(ty);
        float center=dragStartTop+ty+dragView.getHeight()/2f;
        int idx=0;
        for(View sib:dragSiblings){
            if(sib==dragView)continue;
            float sibCenter=sib.getTop()+sib.getHeight()/2f;
            if(center>sibCenter)idx++;
        }
        dragNewIdx=idx;
        // Recompute every sibling's spring target from proximity, on
        // every move (not only when the slot index flips): base shift
        // opens the gap, and as the dragged card closes in on a
        // sibling that sibling is pushed further away and squeezed;
        // once the dragged card passes its centre the base shift takes
        // it to the other side and the squeeze target drops to zero,
        // so the spring rebounds it back to full size with overshoot.
        float slot=dragView.getHeight()+dp(8);
        if(dragView.getLayoutParams() instanceof LinearLayout.LayoutParams){
            LinearLayout.LayoutParams lp=(LinearLayout.LayoutParams)dragView.getLayoutParams();
            slot=dragView.getHeight()+lp.topMargin+lp.bottomMargin;
        }
        for(int i=0;i<dragSiblings.size();i++){
            View sib=dragSiblings.get(i);
            if(sib==dragView)continue;
            float[] tg=dragSibTarget.get(sib);
            if(tg==null)continue;
            float shift=0;
            if(dragOldIdx<dragNewIdx&&i>dragOldIdx&&i<=dragNewIdx)shift=-slot;
            else if(dragOldIdx>dragNewIdx&&i<dragOldIdx&&i>=dragNewIdx)shift=slot;
            float sibCenter=sib.getTop()+shift+sib.getHeight()/2f;
            float dist=Math.abs(center-sibCenter);
            float p=Math.max(0f,Math.min(1f,1f-dist/slot));
            p=p*p*(3f-2f*p); // smoothstep: gentle first touch
            float dir=sibCenter>=center?1f:-1f;
            tg[0]=shift+dir*p*p*dp(12);
            tg[1]=p;
        }
    }
    void endDrag(boolean cancelled){
        if(!dragging||dragView==null){dragging=false;dragView=null;return;}
        final View view=dragView;
        final RowMeta meta=(RowMeta)view.getTag();
        dragging=false; dragView=null; dragCandidate=null;
        dragHandler.removeCallbacks(dragAutoScroll);
        dragHandler.removeCallbacks(dragPhysics);
        dragSibState.clear(); dragSibTarget.clear();
        suppressClickUntil=System.currentTimeMillis()+350;
        if(view.getParent()!=null)
            view.getParent().requestDisallowInterceptTouchEvent(false);
        final LinearLayout parent=(LinearLayout)view.getParent();
        // FLIP: remember every card's visual top, reorder the children,
        // then animate from the old visual spot to the new layout spot -
        // the dropped card lands with a slight elastic overshoot.
        final java.util.HashMap<View,Float> visualTop=new java.util.HashMap<>();
        for(View sib:dragSiblings)visualTop.put(sib,sib.getTop()+sib.getTranslationY());
        if(!cancelled&&dragNewIdx!=dragOldIdx&&parent!=null){
            View target=dragSiblings.get(dragNewIdx);
            int targetChild=parent.indexOfChild(target);
            parent.removeView(view);
            int insertAt=parent.indexOfChild(target);
            if(dragNewIdx>dragOldIdx)insertAt+=1;
            if(insertAt<0)insertAt=targetChild;
            parent.addView(view,Math.min(insertAt,parent.getChildCount()));
            persistDayOrder(parent,meta.date);
        }
        for(View sib:dragSiblings){
            if(sib!=view){
                sib.animate().cancel();sib.setTranslationY(0f);
                // Release any leftover squeeze with an elastic rebound
                // (slight overshoot past full size, then settle).
                sib.animate().scaleX(1f).scaleY(1f).setDuration(340)
                    .setInterpolator(new OvershootInterpolator(2.2f)).start();
            }
        }
        view.animate().cancel();
        // Physical settle: shadow shrinks/tightens/darkens back as
        // the card lands (300ms, same as the landing animation),
        // then clearShadow in the end action removes it cleanly.
        animateShadowLift(meta,view,0f,300);
        // v16.47: rim/sheen fade back in across the landing
        // (was: instant restore in the end action = flash).
        setDragPlainEdge(meta,false);
        final float fromTop=visualTop.containsKey(view)?visualTop.get(view):view.getTop();
        final ArrayList<View> sibsSnapshot=new ArrayList<>(dragSiblings);
        view.getViewTreeObserver().addOnGlobalLayoutListener(
            new ViewTreeObserver.OnGlobalLayoutListener(){
                public void onGlobalLayout(){
                    view.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                    for(View sib:sibsSnapshot){
                        if(sib==view||!visualTop.containsKey(sib))continue;
                        float dy=visualTop.get(sib)-sib.getTop();
                        if(Math.abs(dy)>1f){
                            sib.setTranslationY(dy);
                            sib.animate().translationY(0f).setDuration(300)
                                .setInterpolator(new OvershootInterpolator(0.9f)).start();
                        }
                    }
                    view.setTranslationY(fromTop-view.getTop());
                    view.animate().translationY(0f).scaleX(1f).scaleY(1f)
                        .setDuration(300)
                        .setInterpolator(new OvershootInterpolator(1.15f))
                        .withEndAction(()->{view.setZ(0f);
                            clearShadow(meta);
                            // v16.47: no plainEdge flip / layer
                            // toggle here - both already settled
                            // smoothly during the landing.
                        }).start();
                }});
        if(parent!=null)parent.requestLayout();
        dragSiblings.clear();
    }
    // Persist the visible same-day order; other days and all totals are
    // untouched, so date grouping and statistics cannot break. Under
    // 查询 filters only a subset of the day is visible: merge the new
    // visible order back into the day's full order (visible records
    // keep the slots they occupied, hidden ones keep their relative
    // order) so sort_order never collides or scrambles hidden rows.
    void persistDayOrder(LinearLayout parent,String date){
        ArrayList<Long> visible=new ArrayList<>();
        for(int i=0;i<parent.getChildCount();i++){
            View ch=parent.getChildAt(i);
            if(ch.getTag() instanceof RowMeta){
                RowMeta m=(RowMeta)ch.getTag();
                if(m.draggable&&date.equals(m.date))visible.add(m.id);
            }
        }
        if(visible.isEmpty())return;
        HashSet<Long> visSet=new HashSet<>(visible);
        ArrayList<Long> merged=new ArrayList<>();
        Cursor c=db.rawQuery("SELECT id FROM records WHERE date=? AND ledger=? ORDER BY "+ORDER_MANUAL,
            new String[]{date,ledger()});
        int vi=0;
        while(c.moveToNext()){
            long id=c.getLong(0);
            merged.add(visSet.contains(id)&&vi<visible.size()?visible.get(vi++):id);
        }
        c.close();
        while(vi<visible.size())merged.add(visible.get(vi++));
        int pos=1;
        db.beginTransaction();
        try{
            for(long id:merged){
                ContentValues v=new ContentValues();
                v.put("sort_order",pos++);
                db.update("records",v,"id=?",new String[]{""+id});
            }
            db.setTransactionSuccessful();
        }finally{db.endTransaction();}
    }
    String dayLabel(String date){
        try{Date d=new SimpleDateFormat("yyyy-MM-dd",Locale.CHINA).parse(date);
            Calendar cal=Calendar.getInstance();cal.add(Calendar.DATE,-1);
            String yest=new SimpleDateFormat("yyyy-MM-dd",Locale.CHINA).format(cal.getTime());
            String base=new SimpleDateFormat("M月d日 EEEE",Locale.CHINA).format(d);
            if(date.equals(todayStr()))return "今天 · "+base;
            if(date.equals(yest))return "昨天 · "+base; return base;
        }catch(Exception e){return date;}
    }

    // ---------- Budget / Accounts ----------
    float budget(){return getSharedPreferences("jizhang",MODE_PRIVATE).getFloat("budget",0f);}
    LinearLayout budgetCard(double exp){
        LinearLayout c=card(); float b=budget();
        LinearLayout h=new LinearLayout(this);h.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout bh=new LinearLayout(this);bh.setGravity(Gravity.CENTER_VERTICAL);
        bh.addView(new LineIconView("__line_budget__"),lp(dp(24),dp(24)));
        TextView btv=tv("本月预算",16,INK,true);btv.setPadding(dp(8),0,0,0);bh.addView(btv);
        h.addView(bh,lpw(1));
        h.addView(tv(b>0?money(exp)+" / "+money(b):"未设置",13,b>0&&exp>b?RED:SUB,b>0));
        c.addView(h);
        if(b>0){
            double frac=Math.min(1,exp/b);
            ProportionBarView bar=new ProportionBarView(frac,
                exp>b?RED:(frac>0.8?ORANGE:GREEN));
            LinearLayout.LayoutParams bp=lp(-1,dp(10));bp.topMargin=dp(12);c.addView(bar,bp);
            Calendar now=Calendar.getInstance();
            int remainDays=Math.max(1,now.getActualMaximum(Calendar.DAY_OF_MONTH)-now.get(Calendar.DAY_OF_MONTH)+1);
            String tip=exp>b?("⚠️ 已超支 "+money(exp-b)+"（"+Math.round(exp/b*100)+"%）")
                :("已用 "+Math.round(exp/b*100)+"% · 还剩 "+money(b-exp)+" · 每天可用 "+money((b-exp)/remainDays));
            TextView t=tv(tip,12,exp>b?RED:SUB,false);t.setPadding(0,dp(10),0,0);c.addView(t);
        }else{
            TextView t=tv("点这里设置每月预算，超支会提醒你",13,SUB,false);t.setPadding(0,dp(8),0,0);c.addView(t);
        }
        c.setOnClickListener(v->{
            // v16.89: in account edit mode the budget capsule
            // only wobbles - tap exits edit, never opens 设置.
            if(themeEditMode&&dragIsAccount){exitThemeEdit();return;}
            setBudgetDialog();}); pressAnim(c);
        return c;
    }
    void setBudgetDialog(){
        EditText et=new EditText(this);et.setHint("每月预算金额，如 1500");
        et.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);
        if(budget()>0)et.setText(new DecimalFormat("0.##").format(budget()));
        et.setBackground(glassSoft(16).asCard());et.setPadding(dp(16),dp(13),dp(16),dp(13));
        LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(22),dp(22),dp(22),dp(4));
        LinearLayout bth=new LinearLayout(this);bth.setGravity(Gravity.CENTER_VERTICAL);
        bth.setPadding(0,0,0,dp(14));
        bth.addView(new LineIconView("__line_budget__"),lp(dp(26),dp(26)));
        TextView bt=tv("本月预算",18,INK,true);bt.setPadding(dp(8),0,0,0);bth.addView(bt);
        box.addView(bth);
        box.addView(et,lp(-1,-2));
        Button clear=pillButton("清除",2),cancel=pillButton("取消",0),save=pillButton("保存",1);
        LinearLayout row=pillRow(clear,cancel,save);
        LinearLayout.LayoutParams rp=lp(-1,-2);rp.topMargin=dp(18);rp.bottomMargin=dp(14);
        box.addView(row,rp);
        GlassDialog dlg=new GlassDialog(this); dlg.setContentView(box);
        dlg.hideKeyboardOnDismiss=true; // v15.4: smooth IME+shrink
        clear.setOnClickListener(v->{getSharedPreferences("jizhang",MODE_PRIVATE).edit().remove("budget").apply();dlg.dismissThen(()->refreshAll());});
        cancel.setOnClickListener(v->dlg.dismiss());
        save.setOnClickListener(v->{
            try{float val=Float.parseFloat(et.getText().toString().trim());
                if(val<=0)throw new Exception();
                getSharedPreferences("jizhang",MODE_PRIVATE).edit().putFloat("budget",val).apply();
                hapticConfirm();dlg.dismissThen(()->{refreshAll();toast("预算设置好啦");});
            }catch(Exception e){toast("输入有效金额哦");}
        });
        showPrepared(dlg,360,0.45f);
    }
    // Editable accounts: key is stable (records store it), name/initial balance are user-editable; icon is fixed.
    static class Account{String key,name,icon;double initial;
        Account(String k,String n,String i,double v){key=k;name=n;icon=i;initial=v;}}
    String cleanField(String v){return v==null?"":v.replace("\t"," ").replace("\n"," ").trim();}
    ArrayList<Account> accCache=null;
    ArrayList<Account> loadAccounts(){
        if(accCache!=null)return accCache;
        ArrayList<Account> list=new ArrayList<>();
        String raw=getSharedPreferences("jizhang",MODE_PRIVATE).getString("accounts_v1","");
        if(raw!=null&&!raw.isEmpty()){
            for(String line:raw.split("\n")){
                String[] f=line.split("\t",-1);
                if(f.length>=4){try{String icn=f[2];
                    if(f[1].contains("微信")||f[0].contains("微信"))icn="__wechat__";
                    else if(f[1].contains("支付宝")||f[0].contains("支付宝"))icn="__alipay__";
                    // v17.80 owner: 现金/其他账户图标和银行卡一样了 - force distinct
                    else if(f[1].contains("现金")||f[0].contains("现金"))icn="__line_cash__";
                    else if(f[1].contains("银行卡")||f[0].contains("银行卡")||f[1].contains("银行"))icn="__line_card__";
                    else if(f[1].contains("校园卡")||f[0].contains("校园卡"))icn="__line_school__";
                    else if(f[1].contains("其他账户")||f[0].contains("其他账户"))icn="__line_dots__";
                    list.add(new Account(f[0],f[1],icn,Double.parseDouble(f[3])));}catch(Exception e){}}
            }
        }
        if(list.isEmpty()){
            for(int i=0;i<ACCOUNTS.length;i++)list.add(new Account(ACCOUNTS[i],ACCOUNTS[i],ACCOUNT_ICONS[i],0));
            saveAccounts(list);
        }
        accCache=list;
        return list;
    }
    void saveAccounts(ArrayList<Account> list){accCache=list;
        StringBuilder sb=new StringBuilder();
        for(Account a:list){
            if(sb.length()>0)sb.append("\n");
            sb.append(cleanField(a.key)).append("\t").append(cleanField(a.name)).append("\t")
              .append(cleanField(a.icon)).append("\t").append(a.initial);
        }
        getSharedPreferences("jizhang",MODE_PRIVATE).edit().putString("accounts_v1",sb.toString()).apply();
    }
    Account findAccount(String key){
        if(key==null)return null;
        for(Account a:loadAccounts())if(a.key.equals(key))return a;
        return null;
    }
    String accountDisplay(String key){
        Account a=findAccount(key); return a!=null?a.name:(key==null?"":key);
    }
    double accountFlow(String key,int type){
        return sum("SELECT COALESCE(SUM(amount),0) FROM records WHERE type="+type+" AND account=?",key);
    }
    double accountBalance(Account a){return a.initial+accountFlow(a.key,1)-accountFlow(a.key,0);}
    String accountIcon(String a){
        Account acc=findAccount(a);
        if(acc!=null&&!acc.icon.isEmpty())return acc.icon;
        // v16.16: legacy/custom account keys not in the account list
        // still get their proper icon (微信/支付宝 brand, 现金/银行卡/
        // 校园卡/其他账户 emoji) instead of a generic wallet.
        if(a!=null){
            for(int i=0;i<ACCOUNTS.length;i++)if(ACCOUNTS[i].equals(a))return ACCOUNT_ICONS[i];
            if(a.contains("微信"))return "__wechat__";
            if(a.contains("支付宝"))return "__alipay__";
            if(a.contains("现金"))return "💵";
            if(a.contains("银行卡")||a.contains("银行"))return "💳";
            if(a.contains("校园卡"))return "🎓";
        }
        return "__line_wallet__";
    }
    EditText dialogField(String hint,String text,int inputType){
        EditText e=new EditText(this);e.setHint(hint);e.setText(text);e.setTextSize(15);
        // v17.80 owner: 新增账户弹窗输入框文字/提示深色主题改白色
        e.setTextColor(darkTheme()?Color.WHITE:INK);
        e.setHintTextColor(darkTheme()?0xB3FFFFFF:SUB);
        e.setInputType(inputType);e.setBackground(glassSoft(22).asCard());e.setPadding(dp(18),dp(13),dp(18),dp(13));
        e.setSingleLine(true);return e;
    }
    void editAccountDialog(final Account existing){
        final boolean isNew=existing==null;
        final Account acc=isNew?new Account("acc_"+System.currentTimeMillis(),"","__line_wallet__",0):existing;
        double inc=isNew?0:accountFlow(acc.key,1), exp=isNew?0:accountFlow(acc.key,0);
        double curBal=isNew?0:acc.initial+inc-exp;
        LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(22),dp(22),dp(22),dp(4));
        TextView at=tv(isNew?"＋ 新增账户":"✏️ 修改账户",18,INK,true);
        at.setPadding(0,0,0,dp(14));box.addView(at);
        final EditText nameEt=dialogField("账户名称，如 现金 / 微信 / 支付宝",acc.name,InputType.TYPE_CLASS_TEXT);
        final EditText balEt=dialogField("当前余额，如 500（可填负数）",
            new DecimalFormat("0.##").format(curBal),
            InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL|InputType.TYPE_NUMBER_FLAG_SIGNED);
        for(EditText e:new EditText[]{nameEt,balEt}){
            LinearLayout.LayoutParams ep=lp(-1,-2);ep.bottomMargin=dp(10);box.addView(e,ep);
        }
        TextView tip=tv(isNew?"填好名称和现在的余额，之后记账选这个账户，余额会自动增减。"
            :("累计收入 "+money(inc)+" · 累计支出 "+money(exp)+"\n直接改「当前余额」就会校准好，不会改动你的流水记录。"),
            12,SUB,false);
        tip.setPadding(dp(4),dp(2),dp(4),dp(6));box.addView(tip);
        Button del=isNew?null:pillButton("删除账户",2);
        Button cancel=pillButton("取消",0),save=pillButton("保存",1);
        LinearLayout row=isNew?pillRow(cancel,save):pillRow(del,cancel,save);
        LinearLayout.LayoutParams rp=lp(-1,-2);rp.topMargin=dp(14);rp.bottomMargin=dp(14);
        box.addView(row,rp);
        final GlassDialog dlg=new GlassDialog(this); dlg.setContentView(box);
        dlg.hideKeyboardOnDismiss=true; // v15.4: smooth IME+shrink
        cancel.setOnClickListener(v->dlg.dismiss());
        save.setOnClickListener(v->{
                String name=cleanField(nameEt.getText().toString());
                if(name.isEmpty()){toast("先填账户名称哦");return;}
                double want;
                try{String t=balEt.getText().toString().trim().replace(",","").replace("¥","");
                    want=t.isEmpty()?0:Double.parseDouble(t);}
                catch(Exception e){toast("余额填数字哦，如 500");return;}
                String icon=acc.icon==null||acc.icon.isEmpty()?"__line_wallet__":acc.icon;
                if(name.contains("微信"))icon="__wechat__";
                else if(name.contains("支付宝"))icon="__alipay__";
                else if(name.contains("现金"))icon="__line_cash__";
                else if(name.contains("银行卡")||name.contains("银行"))icon="__line_card__";
                else if(name.contains("校园卡"))icon="__line_school__";
                else if(name.contains("其他账户"))icon="__line_dots__";
                ArrayList<Account> list=loadAccounts();
                Account target=null;
                for(Account a:list)if(a.key.equals(acc.key))target=a;
                if(target==null){target=acc;list.add(target);}
                target.name=name;target.icon=icon;
                // calibrate initial amount so displayed balance equals what user typed
                target.initial=want-(accountFlow(target.key,1)-accountFlow(target.key,0));
                saveAccounts(list);hapticConfirm();
                dlg.dismissThen(()->{refreshAll();toast("「"+name+"」余额已改成 "+money(want));});
            });
        if(!isNew){
            del.setOnClickListener(v->{
                    ArrayList<Account> list=loadAccounts();
                    if(list.size()<=1){toast("至少留一个账户哦");return;}
                    long n=count("SELECT COUNT(*) FROM records WHERE account=?",acc.key);
                    showIosConfirm("删除「"+acc.name+"」？",
                        n>0?("这个账户有 "+n+" 笔流水，删除后流水还在，但这个账户的余额不再算进总资产。")
                            :"删除后总资产会重新计算。",
                        "删除",true,()->{
                            ArrayList<Account> l2=loadAccounts();
                            for(int i=l2.size()-1;i>=0;i--)if(l2.get(i).key.equals(acc.key))l2.remove(i);
                            saveAccounts(l2);dlg.dismissThen(()->{refreshAll();toast("账户已删除");});
                        });
            });
        }
        showPrepared(dlg,360,0.5f);
    }

    // ---- Export/import sync with the WeChat mini-program (owner-requested 2026-12-26).
    // Unified JSON: {app:"chunjizhang",formatVersion:1,exportedAt,budget,
    // accounts:[{name,balance}],records:[{amount,category,note,date,time,type,account}]}
    String buildSyncJson()throws Exception{
        JSONObject root=new JSONObject();
        root.put("app","chunjizhang");root.put("formatVersion",1);
        root.put("exportedAt",new SimpleDateFormat("yyyy-MM-dd HH:mm:ss",Locale.CHINA).format(new Date()));
        root.put("budget",budget());
        JSONArray accs=new JSONArray();
        for(Account a:loadAccounts()){
            JSONObject o=new JSONObject();o.put("name",a.name);o.put("balance",accountBalance(a));accs.put(o);
        }
        root.put("accounts",accs);
        JSONArray recs=new JSONArray();
        Cursor c=db.rawQuery("SELECT amount,category,note,date,time,type,account,sort_order FROM records ORDER BY date,sort_order,time,id",null);
        while(c.moveToNext()){
            JSONObject o=new JSONObject();
            o.put("amount",c.getDouble(0));o.put("category",c.getString(1)==null?"":c.getString(1));
            o.put("note",c.getString(2)==null?"":c.getString(2));o.put("date",c.getString(3));
            o.put("time",c.getString(4)==null?"":c.getString(4));
            o.put("type",c.getInt(5)==1?"income":"expense");
            o.put("account",accountDisplay(c.getString(6)));o.put("sortOrder",c.getInt(7));
            recs.put(o);
        }
        c.close();root.put("records",recs);
        return root.toString(2);
    }
    void exportSync(){
        Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("application/json");
        i.putExtra(Intent.EXTRA_TITLE,"chunjizhang-sync.json");
        try{startActivityForResult(i,7101);}catch(Exception e){toast("打不开文件选择");}
    }
    void importSyncPick(){
        Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("*/*");
        try{startActivityForResult(i,7102);}catch(Exception e){toast("打不开文件选择");}
    }
    protected void onActivityResult(int req,int res,Intent data){
        super.onActivityResult(req,res,data);
        if(res!=RESULT_OK||data==null||data.getData()==null)return;
        Uri uri=data.getData();
        if(req==7101){
            try(OutputStream out=getContentResolver().openOutputStream(uri)){
                out.write(buildSyncJson().getBytes("UTF-8"));toast("已导出同步文件");
            }catch(Exception e){toast("导出失败");}
        }else if(req==7102){
            try{
                ByteArrayOutputStream bos=new ByteArrayOutputStream();
                InputStream in=getContentResolver().openInputStream(uri);byte[] buf=new byte[8192];int n;
                while((n=in.read(buf))>0)bos.write(buf,0,n);in.close();
                final String text=new String(bos.toByteArray(),"UTF-8");
                JSONObject root=new JSONObject(text);
                if(!"chunjizhang".equals(root.optString("app"))||root.optInt("formatVersion",0)!=1
                   ||!root.has("records")||!root.has("accounts")){toast("不是淳记账同步文件");return;}
                int rc=root.getJSONArray("records").length();
                showIosConfirm("导入同步数据？","将覆盖当前全部账目、账户和预算（文件里有 "+rc+" 笔记录），覆盖后找不回来。","覆盖导入",true,()->applySyncJson(text));
            }catch(Exception e){toast("文件读不了，没改动现有数据");}
        }
    }
    void applySyncJson(String text){
        try{
            JSONObject root=new JSONObject(text);
            JSONArray recs=root.getJSONArray("records"),accs=root.getJSONArray("accounts");
            // validate everything first; only then touch existing data
            for(int i=0;i<recs.length();i++){
                JSONObject o=recs.getJSONObject(i);
                if(o.getDouble("amount")<0||o.getString("date").length()<10)throw new Exception("bad record");
                String t=o.getString("type");if(!t.equals("income")&&!t.equals("expense"))throw new Exception("bad type");
            }
            for(int i=0;i<accs.length();i++){accs.getJSONObject(i).getString("name");accs.getJSONObject(i).getDouble("balance");}
            db.beginTransaction();
            try{
                db.delete("records",null,null);
                HashMap<String,Double> flow=new HashMap<>();
                for(int i=0;i<recs.length();i++){
                    JSONObject o=recs.getJSONObject(i);
                    ContentValues v=new ContentValues();
                    v.put("amount",o.getDouble("amount"));v.put("category",o.optString("category","其他"));
                    v.put("note",o.optString("note",""));v.put("date",o.getString("date"));
                    v.put("time",o.optString("time",""));v.put("type",o.getString("type").equals("income")?1:0);
                    String acc=o.optString("account","现金");v.put("account",acc);
                    v.put("sort_order",o.optInt("sortOrder",0));
                    db.insert("records",null,v);
                    double f=flow.containsKey(acc)?flow.get(acc):0;
                    flow.put(acc,f+(o.getString("type").equals("income")?o.getDouble("amount"):-o.getDouble("amount")));
                }
                ArrayList<Account> list=new ArrayList<>();
                for(int i=0;i<accs.length();i++){
                    JSONObject o=accs.getJSONObject(i);String name=o.getString("name");
                    String icon=name.contains("微信")?"__wechat__":name.contains("支付宝")?"__alipay__":"__line_wallet__";
                    double f=flow.containsKey(name)?flow.get(name):0;
                    list.add(new Account(name,name,icon,o.getDouble("balance")-f));
                }
                if(list.isEmpty())list.add(new Account("现金","现金","__line_cash__",0));
                saveAccounts(list);
                getSharedPreferences("jizhang",MODE_PRIVATE).edit().putFloat("budget",(float)root.optDouble("budget",0)).apply();
                db.setTransactionSuccessful();
            }finally{db.endTransaction();}
            refreshAll();toast("导入完成");
        }catch(Exception e){toast("导入失败，没改动现有数据");}
    }
    // v16.99: delete from account edit-mode × (same rules as the
    // 修改账户 dialog delete: keep >=1 account, records stay).
    void confirmDeleteAccount(final Account acc){
        ArrayList<Account> list=loadAccounts();
        if(list.size()<=1){toast("至少留一个账户哦");return;}
        long n=count("SELECT COUNT(*) FROM records WHERE account=?",acc.key);
        showIosConfirm("删除「"+acc.name+"」？",
            n>0?("这个账户有 "+n+" 笔流水，删除后流水还在，但这个账户的余额不再算进总资产。")
                :"删除后总资产会重新计算。",
            "删除",true,()->{
                ArrayList<Account> l2=loadAccounts();
                for(int i=l2.size()-1;i>=0;i--)if(l2.get(i).key.equals(acc.key))l2.remove(i);
                saveAccounts(l2);exitThemeEdit();refreshAll();toast("账户已删除");
            });
    }
    void buildAssets(){
        if(themeEditMode&&dragIsAccount)exitThemeEdit();
        assetJiggleViews.clear(); accountBadges.clear(); // v16.89 registry rebuilt below
        LinearLayout page=pages[3]; page.removeAllViews();
        page.addView(header("资产","账户与预算",false));
        double allInc=sum("SELECT COALESCE(SUM(amount),0) FROM records WHERE type=1");
        double allExp=sum("SELECT COALESCE(SUM(amount),0) FROM records WHERE type=0");
        ArrayList<Account> accounts=loadAccounts();
        double totalAssets=0; for(Account a:accounts)totalAssets+=accountBalance(a);
        LinearLayout sc=new LinearLayout(this);sc.setOrientation(LinearLayout.VERTICAL);
        sc.setBackground(glassDark(32).asCard().asNoFrost());sc.setPadding(dp(24),dp(22),dp(24),dp(22));sc.setElevation(0);
        sc.addView(tv("总资产（所有账户余额相加）",13,lightSummary()?SUB:0xFFE8EDF7,false));
        sc.addView(tv(money(totalAssets),40,lightSummary()?INK:Color.WHITE,true));
        LinearLayout row=new LinearLayout(this);row.setPadding(0,dp(14),0,0);
        miniStat(row,"累计收入",money(allInc),0xFF30D158);
        miniStat(row,"累计支出",money(allExp),lightSummary()?0xFFFF3B30:0xFFFFD60A);
        sc.addView(row);
        // v16.90 (owner: 顶上那个板块没抖动): the top 总资产 dark
        // card wobbles in account edit mode like every other
        // capsule; it was never registered in v16.89 (the 明细
        // summary card was registered by mistake instead).
        sc.setOnClickListener(v->{
            if(themeEditMode&&dragIsAccount)exitThemeEdit();});
        addCard(page,sc,20); assetJiggleViews.add(sc); // 总资产卡
        // budget
        String m=ym(Calendar.getInstance());
        double mExp=sum("SELECT COALESCE(SUM(amount),0) FROM records WHERE type=0 AND date LIKE ?",m+"%");
        LinearLayout budget=budgetCard(mExp);
        addCard(page,budget,14); assetJiggleViews.add(budget); // 本月预算
        // accounts (tap any row to edit name / balance; icon fixed)
        page.addView(section("资产账户 · 点按可修改"));
        LinearLayout ac=card();
        ac.setClipChildren(false);ac.setClipToPadding(false);
        // v16.87: rows live in their own list so long-press drag
        // reorders only accounts （新增账户/提示 stay put below).
        LinearLayout accList=new LinearLayout(this);
        accList.setOrientation(LinearLayout.VERTICAL);
        accList.setClipChildren(false);accList.setClipToPadding(false);
        ac.addView(accList);
        for(int i=0;i<accounts.size();i++){
            final Account acc=accounts.get(i);
            String a=acc.key;
            double inc=accountFlow(a,1), exp=accountFlow(a,0);
            double mi=sum("SELECT COALESCE(SUM(amount),0) FROM records WHERE type=1 AND account=? AND date LIKE ?",a,m+"%");
            double me=sum("SELECT COALESCE(SUM(amount),0) FROM records WHERE type=0 AND account=? AND date LIKE ?",a,m+"%");
            double bal=acc.initial+inc-exp;
            LinearLayout r=new LinearLayout(this);r.setGravity(Gravity.CENTER_VERTICAL);
            r.setPadding(dp(10),dp(10),dp(10),dp(10));r.setBackground(glassSoft(26).asCard());
            View ic=iconView(acc.icon.isEmpty()?"__line_wallet__":acc.icon,21); // left icon: no border/frame/background
            r.addView(ic,lp(dp(44),dp(44)));
            LinearLayout mid=new LinearLayout(this);mid.setOrientation(LinearLayout.VERTICAL);mid.setPadding(dp(12),0,dp(8),0);mid.setMinimumWidth(0);
            mid.addView(tv(acc.name,15,INK,true));
            TextView subTv=tv("本月 +"+money(mi)+" / -"+money(me),12,SUB,false);subTv.setSingleLine(true);
            // v17.00: long amounts (e.g. -¥1,072.70) were clipped by
            // the balance column - auto-shrink 12->8sp to fit whole.
            subTv.setAutoSizeTextTypeUniformWithConfiguration(7,12,1,android.util.TypedValue.COMPLEX_UNIT_SP);
            subTv.setEllipsize(null);subTv.setHorizontallyScrolling(false);
            // v17.09: autosize only shrinks when width is constrained -
            // wrap_content measured full text and got clipped by balance.
            mid.addView(subTv,lp(-1,-2));
            r.addView(mid,lpw(1));
            LinearLayout right=new LinearLayout(this);right.setOrientation(LinearLayout.VERTICAL);right.setGravity(Gravity.END);
            TextView balTv=tv(money(bal),16,bal>=0?INK:RED,true);balTv.setGravity(Gravity.END);right.addView(balTv);
            // v16.11 (owner 2026-12-26): one-decimal share so small
            // accounts （现金 ¥10 / 银行卡 ¥6.80 of ~¥2,375) read
            // 0.4% / 0.3% instead of rounding down to 0%.
            TextView pct=tv(totalAssets!=0?String.format(Locale.CHINA,"%.1f%%",bal/totalAssets*100):"0.0%",11,SUB,false);
            pct.setGravity(Gravity.END);right.addView(pct);
            r.addView(right);
            r.setTag(acc);
            r.setClickable(true);r.setLongClickable(true);
            r.setOnClickListener(v->{
                if(System.currentTimeMillis()<suppressClickUntil)return;
                if(themeEditMode)return; // edit mode: never open 修改
                editAccountDialog(acc);});
            r.setOnLongClickListener(v->{
                themeDragDownRawY=themeDragLastRawY;
                startThemeDrag((View)v.getParent(),true);
                return true;});
            // Same touch model as the colour capsules: idle press
            // shrink + click/long-click/scroll stay alive; in edit
            // mode claim the gesture, drag past 4dp to reorder.
            // v16.88 (owner: 点击空白处可以退出，包括点击它自身
            // 胶囊): a plain tap on an account capsule itself also
            // exits edit mode (never opens 修改); a drag still
            // reorders and stays in edit mode after landing.
            final float[] accDown=new float[2];
            final long[] accDownAt=new long[1];
            r.setOnTouchListener((view,e)->{
                if(themeEditMode){
                    switch(e.getActionMasked()){
                        case MotionEvent.ACTION_DOWN:
                            themeDragCandidate=(View)view.getParent(); // v17.02 drag unit is wrap
                            themeDragDownRawY=e.getRawY();
                            themeDragLastRawY=e.getRawY();
                            accDown[0]=e.getRawX();accDown[1]=e.getRawY();
                            accDownAt[0]=android.os.SystemClock.uptimeMillis();
                            if(view.getParent()!=null)
                                view.getParent()
                                    .requestDisallowInterceptTouchEvent(true);
                            return true;
                        case MotionEvent.ACTION_MOVE:
                            themeDragLastRawY=e.getRawY();
                            if(themeDragCandidate==view.getParent()&&!themeDragging
                               &&Math.abs(e.getRawY()-themeDragDownRawY)>dp(4))
                                startThemeDrag((View)view.getParent(),true);
                            if(themeDragging&&themeDragView==view.getParent())
                                updateThemeDragPosition();
                            return true;
                        case MotionEvent.ACTION_UP:
                        case MotionEvent.ACTION_CANCEL:{
                            boolean wasDragging=themeDragging
                                &&themeDragView==view.getParent();
                            if(wasDragging)
                                endThemeDrag(e.getActionMasked()
                                    ==MotionEvent.ACTION_CANCEL);
                            themeDragCandidate=null;
                            if(view.getParent()!=null)
                                view.getParent()
                                    .requestDisallowInterceptTouchEvent(false);
                            // Tap on the capsule itself exits, same
                            // tap window as the blank-area tap. The
                            // long-press that entered edit mode ends
                            // as a drag (wasDragging), so lifting
                            // that finger never exits immediately.
                            if(!wasDragging
                               &&e.getActionMasked()==MotionEvent.ACTION_UP){
                                float dx=e.getRawX()-accDown[0];
                                float dy=e.getRawY()-accDown[1];
                                if(dx*dx+dy*dy<dp(12)*dp(12)
                                   &&android.os.SystemClock.uptimeMillis()
                                        -accDownAt[0]<450)
                                    exitThemeEdit();
                            }
                            return true;}
                    }
                    return true;
                }
                switch(e.getActionMasked()){
                    case MotionEvent.ACTION_DOWN:
                        themeDragDownRawY=e.getRawY();
                        themeDragLastRawY=e.getRawY();
                        view.animate().cancel();
                        view.animate().scaleX(0.986f).scaleY(0.986f)
                            .setDuration(70)
                            .setInterpolator(new DecelerateInterpolator(1.6f)).start();
                        return false;
                    case MotionEvent.ACTION_MOVE:
                        themeDragLastRawY=e.getRawY();
                        if(themeDragging&&themeDragView==view.getParent()){
                            updateThemeDragPosition();return true;}
                        return false;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        if(themeDragging&&themeDragView==view.getParent()){
                            endThemeDrag(e.getActionMasked()==MotionEvent.ACTION_CANCEL);
                            return true;}
                        view.animate().cancel();
                        if(e.getActionMasked()==MotionEvent.ACTION_CANCEL){
                            view.setScaleX(1f);view.setScaleY(1f);view.setAlpha(1f);
                        }else{
                            view.animate().scaleX(1f).scaleY(1f).setDuration(120)
                                .setInterpolator(new DecelerateInterpolator(1.6f)).start();
                        }
                        return false;
                }
                return false;});
            // v16.99 owner: 账户长按也能进入删除模式 - wrap like
            // record rows so a deep-red × badge sits on the corner;
            // drag/jiggle act on the wrap, tap × confirms delete,
            // blank/capsule tap exits (existing edit-mode rules).
            FrameLayout wrap=new FrameLayout(this);
            wrap.setClipChildren(false);wrap.setClipToPadding(false);
            wrap.setTag(acc);
            LinearLayout.LayoutParams rIn=lp(-1,-2);
            rIn.topMargin=dp(7);rIn.leftMargin=dp(3);rIn.rightMargin=dp(4);
            wrap.addView(r,rIn);
            TextView badge=tv("×",15,Color.WHITE,true);
            badge.setGravity(Gravity.CENTER);badge.setIncludeFontPadding(false);
            badge.setPadding(0,0,0,dp(2));
            badge.setBackground(glassTintDeep(0xFFC40000,60));
            badge.setElevation(0);badge.setContentDescription("删除这个账户");
            badge.setVisibility(View.GONE);
            badge.setOnClickListener(v->confirmDeleteAccount(acc));
            wrap.addView(badge,new FrameLayout.LayoutParams(dp(26),dp(26),Gravity.TOP|Gravity.END));
            accountBadges.add(badge);
            LinearLayout.LayoutParams rp=lp(-1,-2);rp.bottomMargin=dp(2);accList.addView(wrap,rp);
        }
        Button addAcc=new Button(this);addAcc.setText("＋ 新增账户");addAcc.setTextSize(15);
        addAcc.setTextColor(capTextColor(CAP_ADDACC));addAcc.setTypeface(Typeface.DEFAULT_BOLD);
        addAcc.setBackground(capTint(CAP_ADDACC,20)); // v17.34 same capsule arc as chipsaddAcc.setElevation(0);
        addAcc.setIncludeFontPadding(false);addAcc.setPadding(0,0,dp(capReserveR()),dp(capReserveB())); // v17.34addAcc.setMinHeight(0);addAcc.setMinimumHeight(0);
        addAcc.setMinWidth(0);addAcc.setMinimumWidth(0);
        addAcc.setOnClickListener(v->{if(themeEditMode){exitThemeEdit();return;}editAccountDialog(null);});pressAnim(addAcc);
        // Smaller again (owner 2026-12-26: 新增账户再小一点):
        // 128dp -> 112dp wide, 36dp -> 34dp tall, just a snug margin
        // around the 15sp label (font size unchanged).
        LinearLayout.LayoutParams aap=lp(dp(112),dp(34));aap.topMargin=dp(4);aap.gravity=Gravity.CENTER_HORIZONTAL;ac.addView(addAcc,aap); assetJiggleViews.add(addAcc);
        TextView accTip=tv("现金、微信、支付宝、银行卡、校园卡都能点进去改余额；长按账户可拖动排序或点小叉删除，点空白处或账户本身完成。",12,SUB,false);
        accTip.setPadding(dp(4),dp(10),dp(4),0);ac.addView(accTip);
        addCard(page,ac,0);
        // Blank-area tap exits account edit mode (owner: 点击空白处
        // 可以退出编辑模式); rows/buttons consume their own taps.
        exitThemeEditOnBlankTap(page);
        exitThemeEditOnBlankTap(ac);
        exitThemeEditOnBlankTap(accList);
        // minimal sync entry (owner-requested export/import with mini-program)
        LinearLayout syncRow=new LinearLayout(this);syncRow.setPadding(0,dp(14),0,0);
        Button expB=pillButton("导出同步文件",4),impB=pillButton("导入同步文件",4);
        expB.setTextSize(17);impB.setTextSize(17);
        // v16.89: sync capsules wobble in edit mode, tap exits
        // edit instead of exporting/importing.
        expB.setOnClickListener(v->{if(themeEditMode&&dragIsAccount){exitThemeEdit();return;}exportSync();});
        impB.setOnClickListener(v->{if(themeEditMode&&dragIsAccount){exitThemeEdit();return;}importSyncPick();});
        assetJiggleViews.add(expB); assetJiggleViews.add(impB);
        syncRow.addView(expB,new LinearLayout.LayoutParams(0,dp(52),1));
        LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(0,dp(52),1);sp.leftMargin=dp(12);syncRow.addView(impB,sp);
        page.addView(syncRow);
        TextView syncTip=tv("与小程序版同步：导出文件后在小程序资产页导入，或反过来。",11,SUB,false);
        syncTip.setPadding(dp(4),dp(8),dp(4),0);page.addView(syncTip);
        // 界面颜色 entry (owner 2026-12-26): switch 男生蓝/女生粉
        // any time; choice is remembered, first-launch ask never repeats.
        LinearLayout themeRow=new LinearLayout(this);
        themeRow.setGravity(Gravity.CENTER_VERTICAL);
        themeRow.setPadding(dp(18),dp(16),dp(18),dp(16));
        themeRow.setBackground(glass(23).asCard());themeRow.setElevation(0);
        View palIc=iconView("__line_palette__",20); LinearLayout.LayoutParams pip=lp(dp(26),dp(26));pip.rightMargin=dp(8);themeRow.addView(palIc,pip);
        themeRow.addView(tv("界面颜色",15,INK,true),lpw(1));
        TextView themeVal=tv(currentTheme>=0?THEME_NAMES[currentTheme]+" ›":(girlTheme?"女生粉 ›":"男生蓝 ›"),14,accent(),true);
        themeRow.addView(themeVal);
        themeRow.setOnClickListener(v->{
            if(themeEditMode&&dragIsAccount){exitThemeEdit();return;}
            hapticTick();showThemeChooser(false);});
        assetJiggleViews.add(themeRow);
        pressAnim(themeRow);
        LinearLayout.LayoutParams trp=lp(-1,-2);trp.topMargin=dp(14);
        page.addView(themeRow,trp);
        // Footer credit line (owner 2026-12-26): app version + developer,
        // small centred grey text at the very bottom of the assets page.
        TextView credit=tv("淳记账 v17.106 · 开发者：Swag-rizz-3301",11,SUB,false);
        credit.setGravity(Gravity.CENTER);
        credit.setPadding(0,dp(18),0,0);page.addView(credit);
    }
    // Statistics calendar heatmap
    class CalendarHeatView extends View{
        double[] vals;int firstDow;float prog=1;int selDay=0;float downX=0,downY=0;
        // v16.92: per-date jiggle state, driven by startJiggleAnimator.
        // v16.93 (owner: 日历的抖动效果和其他胶囊不一样;每个日期
        // 分别独立抖动,幅度和频率和其他胶囊一致): the maths was
        // already shared, but onDraw re-ran 31 liquid-glass shader
        // surfaces + fresh Paint/String.format allocations EVERY
        // frame, so the calendar dropped frames and lagged behind
        // the GPU-rotated capsules. Now each date tile is rendered
        // ONCE into a bitmap (same shader, same absolute coords)
        // and jiggle frames only rotate those bitmaps about each
        // tile centre - same 1.0deg/34rad/s jiggleRotation, same
        // animator clock t, same golden-ratio phase formula as
        // record rows/extra capsules, independent phase per date.
        boolean jiggleOn=false;double jiggleT=0;
        void setJiggle(boolean on,double t){
            if(on!=jiggleOn)setLayerType(on?View.LAYER_TYPE_HARDWARE
                :View.LAYER_TYPE_NONE,null);
            jiggleOn=on;jiggleT=t;invalidate();}
        final Paint calTp=new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint calP=new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint calDn=new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint calAv=new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint calRing=new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint calBmpP=new Paint(Paint.ANTI_ALIAS_FLAG
            |Paint.FILTER_BITMAP_FLAG);
        final RectF calTile=new RectF(),calRr=new RectF();
        Bitmap[] tileBmps=null;int tileBmpSize=0;long tileCacheKey=0;
        double calMax=0;String[] calExact=null;
        final String[] CAL_WK={"日","一","二","三","四","五","六"};
        // v16.92 (owner: 选中的框右边被遮住了一些): the selected ring
        // is side+3dp = exactly one cell wide with a 2.5dp stroke
        // centred on its edge, so in column 0/6 it spilled ~1.25dp
        // past the view edge and the card clipped it (right side in
        // his screenshot, left mirrored). Reserve a 4dp inset on
        // BOTH sides: cells shrink a hair, ring + stroke + jiggle
        // rotation spill (~0.5dp) now sit fully inside, symmetric.
        float calInset(){return dp(4);}
        float cellW(){return (getWidth()-2*calInset())/7f;}
        CalendarHeatView(double[] v,int firstDow,int selDay){super(MainActivity.this);vals=v;this.firstDow=firstDow;this.selDay=selDay;
            setClickable(true);
            // v15.8: no fade-in prog animator - tiles changing
            // alpha while the page scrolls read as ghosting.
        }
        int dayAt(float x,float y){
            if(y<dp(18)||x<calInset()||x>=getWidth()-calInset())return 0;
            float cell=cellW(); // square cells, like iOS app icons
            int col=(int)((x-calInset())/cell), row=(int)((y-dp(18))/cell);
            int day=row*7+col-firstDow+1;
            return (day>=1&&day<=vals.length)?day:0;
        }
        public boolean onTouchEvent(MotionEvent e){
            // Select on tap-up (not down) so starting a page scroll on the
            // calendar does not accidentally pick a date; ScrollView
            // interception sends CANCEL when it becomes a scroll.
            if(e.getAction()==MotionEvent.ACTION_DOWN){downX=e.getX();downY=e.getY();return true;}
            if(e.getAction()==MotionEvent.ACTION_UP){
                float dx=e.getX()-downX,dy=e.getY()-downY;
                int day=dayAt(e.getX(),e.getY());
                if(day>0&&dx*dx+dy*dy<dp(14)*dp(14)){
                    int prev=selDay; selDay=day; invalidate(); performClick();
                    onCalendarDay(day,prev);
                }
                return true;
            }
            return e.getAction()==MotionEvent.ACTION_CANCEL||super.onTouchEvent(e);
        }
        public boolean performClick(){super.performClick();return true;}
        // One date tile (glass+ring+text) at centre cx,cy - used to
        // bake the per-date bitmaps; never called per jiggle frame.
        void drawTileContent(Canvas canvas,int d,float cx,float cy,
                float side){
            double frac=calMax>0?vals[d-1]/calMax:0;
            int alpha=vals[d-1]<=0?26:(int)((70+185*frac)*prog);
            calP.setStyle(Paint.Style.FILL);
            calP.setColor((alpha<<24)|(accent()&0x00FFFFFF));
            calTile.set(cx-side/2f,cy-side/2f,cx+side/2f,cy+side/2f);
            float rad=side*0.225f;
            boolean liquid=false;
            if(android.os.Build.VERSION.SDK_INT>=33){
                int acc=accent();
                try{liquid=LiquidGlass.drawSurface(canvas,calP,calTile,rad,
                    mixC(acc,0xFFFFFFFF,0.25f),acc,
                    mixC(acc,0xFF000000,0.12f),
                    Math.max(0.10f,alpha/255f),false,false,1f,
                    tintC(0.93f),tintC(0.84f),accent(),clash(),dp(1));}
                catch(Throwable t){liquid=false;}
                calP.setShader(null);
                calP.setColor((alpha<<24)|(accent()&0x00FFFFFF));
            }
            if(!liquid)canvas.drawRoundRect(calTile,rad,rad,calP);
            calP.setStyle(Paint.Style.STROKE);
            calP.setStrokeWidth(Math.max(1f,dp(1)));
            calP.setColor(0x99FFFFFF);
            canvas.drawRoundRect(calTile,rad,rad,calP);
            calP.setStyle(Paint.Style.FILL);
            if(d==selDay){
                calRing.setStyle(Paint.Style.STROKE);
                calRing.setStrokeWidth(dp(2.5f));
                calRing.setColor(capColor(CAP_DATE));
                float rs=side+dp(3);
                calRr.set(cx-rs/2f,cy-rs/2f,cx+rs/2f,cy+rs/2f);
                canvas.drawRoundRect(calRr,rs*0.225f,rs*0.225f,calRing);
            }
            boolean dark=frac>0.55;
            calDn.setTextSize(dp(12));
            calDn.setTypeface(Typeface.DEFAULT_BOLD);
            calDn.setTextAlign(Paint.Align.CENTER);
            calDn.setColor(dark?Color.WHITE:INK);
            if(vals[d-1]>0){
                canvas.drawText(""+d,cx,calTile.top+side*0.44f,calDn);
                calAv.setTextAlign(Paint.Align.CENTER);
                calAv.setColor(dark?Color.WHITE:SUB);
                String exact=calExact[d-1];
                calAv.setTextSize(dp(exact.length()<=5?9
                    :(exact.length()<=7?8:7)));
                canvas.drawText(exact,cx,calTile.top+side*0.74f,calAv);
            }else{
                canvas.drawText(""+d,cx,cy+dp(4),calDn);
            }
        }
        void ensureTileCache(float cellW){
            float side=cellW-dp(3);
            int bmpSize=(int)Math.ceil(side+dp(3)+2*dp(4));
            long key=((long)getWidth()<<42)^((long)selDay<<32)
                ^(accent()&0xFFFFFFFFL)^((long)capColor(CAP_DATE)<<8)
                ^clash()^vals.length;
            if(tileBmps!=null&&key==tileCacheKey
                &&bmpSize==tileBmpSize)return;
            if(tileBmps!=null)for(Bitmap b:tileBmps)
                if(b!=null)b.recycle();
            if(calExact==null){
                calExact=new String[vals.length];calMax=0;
                for(int i=0;i<vals.length;i++){
                    calMax=Math.max(calMax,vals[i]);
                    calExact[i]=String.format(Locale.CHINA,"%.2f",vals[i]);
                }
            }
            tileBmps=new Bitmap[vals.length];
            tileBmpSize=bmpSize;tileCacheKey=key;
            for(int d=1;d<=vals.length;d++){
                int pos=firstDow+d-1,row=pos/7,col=pos%7;
                float cx=calInset()+col*cellW+cellW/2f;
                float cy=dp(18)+row*cellW+cellW/2f;
                Bitmap bmp=Bitmap.createBitmap(bmpSize,bmpSize,
                    Bitmap.Config.ARGB_8888);
                Canvas bc=new Canvas(bmp);
                // Translate so the glass shader sees the tile's real
                // on-screen coords, exactly as the old direct draw.
                bc.translate(bmpSize/2f-cx,bmpSize/2f-cy);
                drawTileContent(bc,d,cx,cy,side);
                tileBmps[d-1]=bmp;
            }
        }
        protected void onDraw(Canvas canvas){
            float cellW=cellW(); // square cells
            // v16.94 (owner: 液态玻璃按非常可以了那版改回去):
            // audit vs the v16.73 APK dex showed GlassDrawable /
            // LiquidSurface / LiquidGlass / ThemeGlassDrawable /
            // AuroraView and all three AGSL strings byte-identical,
            // so the material code never changed after v16.73. The
            // one real regression was here: v16.93 baked tiles into
            // software bitmaps, and RuntimeShader cannot run on a
            // software canvas, so tiles silently fell back to flat
            // accent fill - no refraction/specular. Tiles now draw
            // directly on the hardware canvas exactly as v16.73
            // (cached paints/strings kept, zero per-frame alloc).
            if(calExact==null){
                calExact=new String[vals.length];calMax=0;
                for(int i=0;i<vals.length;i++){
                    calMax=Math.max(calMax,vals[i]);
                    calExact[i]=String.format(Locale.CHINA,"%.2f",vals[i]);
                }
            }
            calTp.setColor(SUB);calTp.setTextSize(dp(10));
            calTp.setTextAlign(Paint.Align.CENTER);
            for(int i=0;i<7;i++){
                float x=calInset()+cellW*i+cellW/2;
                int save=canvas.save();
                if(jiggleOn)canvas.rotate(jiggleRotation(jiggleT,
                    (float)(((i+1)*0.6180339887)%1.0)*6.2831855f),
                    x,dp(8));
                canvas.drawText(CAL_WK[i],x,dp(12),calTp);
                canvas.restoreToCount(save);
            }
            float side=cellW-dp(3);
            for(int d=1;d<=vals.length;d++){
                int pos=firstDow+d-1,row=pos/7,col=pos%7;
                float cx=calInset()+col*cellW+cellW/2f;
                float cy=dp(18)+row*cellW+cellW/2f;
                int save=canvas.save();
                // Every date independently: own golden-ratio phase
                // (same formula as record rows), same shared
                // jiggleRotation amplitude/frequency and same
                // animator clock as every other capsule.
                if(jiggleOn)canvas.rotate(jiggleRotation(jiggleT,
                    (float)(((pos+1)*0.6180339887)%1.0)*6.2831855f),
                    cx,cy);
                drawTileContent(canvas,d,cx,cy,side);
                canvas.restoreToCount(save);
            }
        }
        protected void onMeasure(int wSpec,int hSpec){
            int rows=(firstDow+vals.length+6)/7;
            int w=MeasureSpec.getSize(wSpec);
            // row height == cell width, so every day cell is square
            // (v16.92: minus the 4dp side insets, see calInset)
            setMeasuredDimension(w,dp(18)+Math.round(rows*((w-2*calInset())/7f))+dp(4));
        }
    }

    // Tap a calendar date -> that day's ALL bills (expense + income)
    // expand smoothly right under the calendar, same cross-fade motion
    // as the other switches (no page rebuild, no flash).
    void onCalendarDay(int day,int prevDay){
        calSelDate=String.format(Locale.CHINA,"%s-%02d",ym(month),day);
        if(calDayBox==null)return;
        final String date=calSelDate;
        int dir=prevDay==0||day>=prevDay?1:-1;
        crossFadeContent(calDayBox,dir,()->fillDayBills(calDayBox,date));
    }
    void fillDayBills(LinearLayout box,String date){
        box.removeAllViews();
        double dayExp=sum("SELECT COALESCE(SUM(amount),0) FROM records WHERE type=0 AND date=? AND ledger=?",date,ledger());
        double dayInc=sum("SELECT COALESCE(SUM(amount),0) FROM records WHERE type=1 AND date=? AND ledger=?",date,ledger());
        long n=count("SELECT COUNT(*) FROM records WHERE date=? AND ledger=?",date,ledger());
        TextView title=tv(dayLabel(date)+" · 共 "+n+" 笔",16,INK,true);
        title.setPadding(0,dp(4),0,dp(2)); box.addView(title);
        TextView sub=tv("支出 "+money(dayExp)+" · 收入 "+money(dayInc)+" · 结余 "+money(dayInc-dayExp),12,SUB,false);
        sub.setPadding(0,0,0,dp(10)); box.addView(sub);
        if(n==0){
            TextView e=tv("这天没有账单",14,SUB,false);
            e.setGravity(Gravity.CENTER); e.setPadding(0,dp(14),0,dp(14)); box.addView(e);
            return;
        }
        Cursor c=db.rawQuery("SELECT id,amount,category,note,date,type,time,account,tags FROM records WHERE date=? AND ledger=? ORDER BY "+ORDER_MANUAL,
            new String[]{date,ledger()});
        while(c.moveToNext()){
            // draggable=true: calendar day bills reorder by long-press
            // drag exactly like home 流水 (same-day sort_order persists).
            View r=recordRow(c.getLong(0),c.getDouble(1),c.getString(2),c.getString(3),c.getString(4),
                c.getInt(5),c.getString(6),c.getString(7),c.getString(8),true,()->refreshAll());
            // v15.5: badge lives inside the row wrap now; the 4dp is
            // just jiggle/drag spill room inside the card padding.
            // v16.72: split 2+2 so the card stays centred (was all
            // on the right, shifting every row left).
            LinearLayout.LayoutParams rp=lp(-1,-2);
            rp.bottomMargin=dp(1); rp.leftMargin=dp(2); rp.rightMargin=dp(2);
            box.addView(r,rp);
        }
        c.close();
        box.addView(tv("点按可修改，长按抖动删除或拖拽换位",11,SUB,false));
    }

    // ---------- Analysis ----------
    void buildAnalysis(){
        LinearLayout page=pages[1];
        final int keepScroll=scrollers[1]!=null?scrollers[1].getScrollY():0;
        page.removeAllViews();
        page.addView(header("分析","看清每一分钱的去向",true));
        String m=ym(month);
        double exp=sum("SELECT COALESCE(SUM(amount),0) FROM records WHERE type=0 AND date LIKE ? AND ledger=?",m+"%",ledger());
        double inc=sum("SELECT COALESCE(SUM(amount),0) FROM records WHERE type=1 AND date LIKE ? AND ledger=?",m+"%",ledger());
        Calendar prev=(Calendar)month.clone(); prev.add(Calendar.MONTH,-1);
        double prevExp=sum("SELECT COALESCE(SUM(amount),0) FROM records WHERE type=0 AND date LIKE ? AND ledger=?",ym(prev)+"%",ledger());
        long nExp=count("SELECT COUNT(*) FROM records WHERE type=0 AND date LIKE ? AND ledger=?",m+"%",ledger());
        long nInc=count("SELECT COUNT(*) FROM records WHERE type=1 AND date LIKE ? AND ledger=?",m+"%",ledger());
        int daysInMonth=month.getActualMaximum(Calendar.DAY_OF_MONTH);
        Calendar now=Calendar.getInstance();
        int elapsed=(month.get(Calendar.YEAR)==now.get(Calendar.YEAR)&&month.get(Calendar.MONTH)==now.get(Calendar.MONTH))?now.get(Calendar.DAY_OF_MONTH):daysInMonth;
        // Overview
        // v16.12 (owner 2026-12-26): 分析页汇总卡去掉今日支出/
        // 今日收入整行，只保留本月三列 + 较上月/笔数三列；
        // 两行同为等宽三列网格，左边缘对齐、行距均匀，
        // 卡片高度随内容自然收回，不留空洞。明细页今日
        // 两列不受影响。
        LinearLayout ov=card();
        LinearLayout r1=new LinearLayout(this);
        bigStat(r1,"本月支出",money(exp),RED); bigStat(r1,"本月收入",money(inc),GREEN); bigStat(r1,"本月结余",money(inc-exp),INK);
        ov.addView(r1);
        LinearLayout r2=new LinearLayout(this); r2.setPadding(0,dp(16),0,0);
        String cmp=prevExp>0?((exp>=prevExp?"▲ ":"▼ ")+Math.abs(Math.round((exp-prevExp)/prevExp*100))+"%"):"—";
        bigStat(r2,"较上月支出",cmp,exp>prevExp?RED:GREEN);
        bigStat(r2,"支出笔数",nExp+" 笔",INK);
        bigStat(r2,"收入笔数",nInc+" 笔",INK);
        ov.addView(r2);
        addCard(page,ov,20);
        // v15.0 (owner 2026-12-26): the whole period card
        // (segments + bar chart + ranking) is removed; the
        // composition / calendar sections move up naturally.
        // Expense composition (no donut ring, per owner request)
        page.addView(section("本月支出构成"));
        LinearLayout dc=card();
        ArrayList<Float> vals=new ArrayList<>();ArrayList<Integer> cols=new ArrayList<>();ArrayList<String> names=new ArrayList<>();
        for(Object[] g:groupedCats(0,"date LIKE ?",m+"%")){
            vals.add(((Double)g[1]).floatValue());cols.add(colorOf((String)g[0],0));names.add((String)g[0]);}
        if(vals.isEmpty())dc.addView(tv("这个月还没有支出数据",14,SUB,false));
        else{
            TextView hint=tv("点下面分类，查看该分类详细账单",12,SUB,false);
            hint.setGravity(Gravity.CENTER);hint.setPadding(0,0,0,dp(4));dc.addView(hint);
            for(int i=0;i<names.size();i++){
                final String nm=names.get(i);final double amt=vals.get(i);final int col=cols.get(i);
                dc.addView(catBarRow(iconOf(nm,0),nm,amt,exp,col,
                    ()->showCatDetail(0,nm,m,amt,exp,col)));
            }
        }
        addCard(page,dc,0);
        // Income composition (no donut ring, per owner request)
        page.addView(section("本月收入构成"));
        LinearLayout ic2=card();
        ArrayList<Float> ivals=new ArrayList<>();ArrayList<Integer> icols=new ArrayList<>();ArrayList<String> inames=new ArrayList<>();
        for(Object[] g:groupedCats(1,"date LIKE ?",m+"%")){
            ivals.add(((Double)g[1]).floatValue());icols.add(colorOf((String)g[0],1));inames.add((String)g[0]);}
        if(ivals.isEmpty())ic2.addView(tv("这个月还没有收入数据",14,SUB,false));
        else{
            TextView ihint=tv("点下面分类，查看该分类详细账单",12,SUB,false);
            ihint.setGravity(Gravity.CENTER);ihint.setPadding(0,0,0,dp(4));ic2.addView(ihint);
            for(int i=0;i<inames.size();i++){
                final String nm=inames.get(i);final double amt=ivals.get(i);final int col=icols.get(i);
                ic2.addView(catBarRow(iconOf(nm,1),nm,amt,inc,col,
                    ()->showCatDetail(1,nm,m,amt,inc,col)));
            }
        }
        addCard(page,ic2,0);
        // Statistics calendar heatmap
        page.addView(section("支出日历"));
        LinearLayout calCard=card();
        calCard.setTag("calendarCard"); // v16.92: jiggle recurses in, tiles wobble per-date
        calCard.setPadding(dp(10),dp(14),dp(10),dp(14)); // tighter calendar grid
        // Never clip the red × badge / dragged card at the card edge.
        calCard.setClipChildren(true); calCard.setClipToPadding(false); // v15.3 clip to card; badge room is in row margins
        Calendar first=Calendar.getInstance();
        first.set(month.get(Calendar.YEAR),month.get(Calendar.MONTH),1);
        int firstDow=first.get(Calendar.DAY_OF_WEEK)-1;
        double[] dailyExact=new double[daysInMonth];
        for(int d=1;d<=daysInMonth;d++){
            String ds=String.format(Locale.CHINA,"%s-%02d",m,d);
            dailyExact[d-1]=sum("SELECT COALESCE(SUM(amount),0) FROM records WHERE type=0 AND date=? AND ledger=?",ds,ledger());
        }
        if(calSelDate!=null&&!calSelDate.startsWith(m+"-"))calSelDate=null; // month changed
        int selDay=0;
        if(calSelDate!=null){try{selDay=Integer.parseInt(calSelDate.substring(8,10));}catch(Exception e){calSelDate=null;}}
        calCard.addView(new CalendarHeatView(dailyExact,firstDow,selDay),lp(-1,-2));
        calCard.addView(tv("点任意日期，查看当天全部账单 · 颜色越深当天支出越多，日期下为当天真实支出金额",12,SUB,false));
        calDayBox=new LinearLayout(this); calDayBox.setOrientation(LinearLayout.VERTICAL);
        calDayBox.setClipChildren(true); calDayBox.setClipToPadding(false);
        calDayBox.setPadding(0,dp(12),0,0);
        if(calSelDate!=null)fillDayBills(calDayBox,calSelDate);
        else{
            TextView hint=tv("点一个日期，这里显示那天的全部账单",13,SUB,false);
            hint.setGravity(Gravity.CENTER); hint.setPadding(0,dp(10),0,dp(6));
            calDayBox.addView(hint);
        }
        calCard.addView(calDayBox,lp(-1,-2));
        addCard(page,calCard,0);
    }
    void bigStat(LinearLayout row,String label,String val,int color){
        bigStat(row,label,val,color,1f);
    }
    // v16.16: weighted stat columns. Category detail 笔数 is short
    // while 平均每笔/最大一笔 carry full amounts, so equal thirds left
    // a big empty gap after "2 笔" and squeezed the two amounts
    // together (owner screenshots). Detail passes 0.62/1.19/1.19;
    // value size is measured to fit its column (fitAmountSp).
    void bigStat(LinearLayout row,String label,String val,int color,float weight){
        LinearLayout c=new LinearLayout(this);c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(0,0,dp(6),0);
        c.addView(tv(label,12,SUB,false));
        float availDp=weight/3f*322f-8f;
        TextView v=tv(val,fitAmountSp(val,18f,availDp),color,true);
        v.setSingleLine(true);c.addView(v);
        row.addView(c,lpw(weight));
    }
    // v16.20 (owner 2026-12-26): BOTH income and expense detail
    // split by ACCOUNT - first chip 全部收入/全部支出, then one chip
    // per account (own icon + subtotal) filtering the bill list.
    // Icon rule: 全部 -> each bill's account icon; chosen account ->
    // category icon, and the sub-line drops the repeated account
    // name (owner: 已选中微信,详情里为什么还要写一个微信).
    void addAccountChips(LinearLayout box,final int type,
            final java.util.LinkedHashMap<String,Double> byAcc,final double total,
            final ArrayList<View> detailRows,final ArrayList<String> detailRowAccs,
            final ArrayList<String> detailRowAccIcons,final ArrayList<String> detailRowCatIcons,
            final ArrayList<String> detailRowSubsAll,final ArrayList<String> detailRowSubsSel,
            final ScrollView[] detailSv){
        TextView accTitle=tv((type==1?"收入到账户":"支出所用账户")+" · 点账户看该账户详情",12,SUB,true);
        accTitle.setPadding(0,dp(14),0,dp(8));box.addView(accTitle);
        final ArrayList<String> accKeys=new ArrayList<>();
        for(String a:ACCOUNTS)if(byAcc.containsKey(a))accKeys.add(a);
        for(String a:byAcc.keySet())if(!accKeys.contains(a))accKeys.add(a);
        final LinearLayout accChipRow=new LinearLayout(this);
        accChipRow.setClipChildren(false);accChipRow.setClipToPadding(false);
        HorizontalScrollView accHs=new HorizontalScrollView(this);
        accHs.setHorizontalScrollBarEnabled(false);
        accHs.setHorizontalFadingEdgeEnabled(false);
        accHs.setFadingEdgeLength(0);
        accHs.setOverScrollMode(View.OVER_SCROLL_NEVER);
        accHs.setClipChildren(true);accHs.setClipToPadding(false);
        accHs.addView(accChipRow);
        box.addView(accHs,lp(-1,-2));
        final String[] selAcc={null}; // null = 全部收入/全部支出
        final Runnable[] paintAccChips=new Runnable[1];
        paintAccChips[0]=()->{
            accChipRow.removeAllViews();
            View all=chipView(type==1?"__line_star__":"__line_money__",
                (type==1?"全部收入 ":"全部支出 ")+money(total),selAcc[0]==null);
            all.setOnClickListener(v->{hapticTick();selAcc[0]=null;paintAccChips[0].run();});
            accChipRow.addView(all);
            for(String a:accKeys){
                final String ak=a;
                View chip=chipView(accountIcon(ak),
                    accountDisplay(ak)+" "+money(byAcc.get(ak)),ak.equals(selAcc[0]));
                chip.setOnClickListener(v->{hapticTick();
                    selAcc[0]=ak.equals(selAcc[0])?null:ak;paintAccChips[0].run();});
                accChipRow.addView(chip);
            }
            int visible=0;
            for(int i=0;i<detailRows.size();i++){
                boolean show=selAcc[0]==null||selAcc[0].equals(detailRowAccs.get(i));
                detailRows.get(i).setVisibility(show?View.VISIBLE:View.GONE);
                if(i<detailRowAccIcons.size())
                    setRecordRowIcon(detailRows.get(i),selAcc[0]==null
                        ?detailRowAccIcons.get(i):detailRowCatIcons.get(i));
                if(i<detailRowSubsAll.size())
                    setRecordRowSub(detailRows.get(i),selAcc[0]==null
                        ?detailRowSubsAll.get(i):detailRowSubsSel.get(i));
                if(show)visible++;
            }
            if(detailSv[0]!=null){
                ViewGroup.LayoutParams sp=detailSv[0].getLayoutParams();
                // v16.21: fitDetailBox may have capped the list height
                // (tag) so the dialog fits the screen; refiltering must
                // never grow it back past that cap.
                int cap=detailSv[0].getTag() instanceof Integer
                    ?(Integer)detailSv[0].getTag():dp(338);
                sp.height=Math.min(cap,Math.max(1,visible)*dp(82)+dp(8));
                detailSv[0].setLayoutParams(sp);
            }
        };
        paintAccChips[0].run();
    }
    // v16.21 (owner 2026-12-26): detail dialog taller than the screen
    // hid the 关闭 button (only a sliver showed). Measure the built
    // box at dialog width; if it exceeds 88% of screen height (and
    // leaves room for the centre-upper -44dp offset), take the excess
    // out of the bill-list ScrollView height. Header/stats/chips and
    // the 关闭 pill stay fixed and fully visible; bills scroll inside.
    // The capped height is stashed as the ScrollView tag so account
    // chip refiltering cannot grow the list back over the cap.
    void fitDetailBox(LinearLayout box,ScrollView sv){
        if(sv==null)return;
        int width=Math.min(dp(370),
            getResources().getDisplayMetrics().widthPixels-dp(40));
        box.measure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED));
        int screenH=getResources().getDisplayMetrics().heightPixels;
        int maxH=Math.min((int)(screenH*0.88f),screenH-dp(120));
        int excess=box.getMeasuredHeight()-maxH;
        if(excess<=0)return;
        ViewGroup.LayoutParams sp=sv.getLayoutParams();
        int newH=Math.max(dp(82),sp.height-excess);
        sp.height=newH;sv.setLayoutParams(sp);
        sv.setTag(newH);
    }
    // Category detail window: same liquid-glass, big arc-rounded card as
    // every other popup (prepDialog glassDialog 34dp radius, pill button).
    // Shows this category's amount / share / count / average / largest /
    // account split plus every record in it this month; tapping a record
    // opens the usual edit popup, long-press deletes.
    void showCatDetail(final int type,final String cat,final String monthKey,
                       double catAmt,double totalAmt,int color){
        // If the page behind is already in jiggle delete mode (owner
        // 2026-12-26: 分析页长按进入删除模式后点支出构成,里面流水却
        // 没有进入删除模式), the dialog inherits it below; a normal
        // open carries no badges (previous anti-residue fix).
        final String catKey=displayCat(cat,type); // v16.14 merged 红包
        final boolean inheritJiggle=jiggleMode;
        final View prevJiggleScope=jiggleScope;
        // Collect this category's records (match on normalized name so
        // legacy rows like 其他收入/微信收入 land in the right category).
        ArrayList<Object[]> recs=new ArrayList<>();
        double sumAmt=0,maxAmt=0;
        java.util.LinkedHashMap<String,Double> byAcc=new java.util.LinkedHashMap<>();
        Cursor c=db.rawQuery("SELECT id,amount,category,note,date,time,account,tags FROM records"
            +" WHERE type="+type+" AND ledger=? AND date LIKE ? ORDER BY "+ORDER_MANUAL,
            new String[]{ledger(),monthKey+"%"});
        while(c.moveToNext()){
            if(!catKey.equals(displayCat(c.getString(2),type)))continue;
            Object[] rec={c.getLong(0),c.getDouble(1),c.getString(2),c.getString(3),
                c.getString(4),type,c.getString(5),c.getString(6),c.getString(7)};
            recs.add(rec);sumAmt+=c.getDouble(1);
            if(c.getDouble(1)>maxAmt)maxAmt=c.getDouble(1);
            String acc=c.getString(6)==null||c.getString(6).isEmpty()?"现金":c.getString(6);
            Double prev=byAcc.get(acc);byAcc.put(acc,(prev==null?0:prev)+c.getDouble(1));
        }
        c.close();
        if(sumAmt>0)catAmt=sumAmt;
        LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(24),dp(22),dp(24),dp(20));
        // Title: colour dot + icon + category + 支出/收入
        LinearLayout titleRow=new LinearLayout(this);titleRow.setGravity(Gravity.CENTER_VERTICAL);
        View dot=new View(this);dot.setBackground(glassTint(color,60));
        LinearLayout.LayoutParams dotP=lp(dp(14),dp(14));dotP.rightMargin=dp(8);
        titleRow.addView(dot,dotP);
        titleRow.addView(iconView(iconOf(catKey,type),20,true),lp(dp(34),dp(34)));
        TextView title=tv(catKey+" · "+(type==1?"收入":"支出")+"详情",18,INK,true);
        title.setPadding(dp(8),0,0,0);titleRow.addView(title,lpw(1));
        box.addView(titleRow);
        TextView big=tv(money(catAmt),30,color,true);
        big.setPadding(0,dp(10),0,dp(2));box.addView(big);
        String monthLabel=monthKey;
        try{monthLabel=Integer.parseInt(monthKey.substring(0,4))+"年"
            +Integer.parseInt(monthKey.substring(5,7))+"月";}catch(Exception e){}
        box.addView(tv(monthLabel+" · 占本月"+(type==1?"总收入 ":"总支出 ")
            +pctStr(totalAmt>0?catAmt/totalAmt:0)+"（共 "+money(totalAmt)+"）",13,SUB,false));
        // Share bar in the category colour
        double frac=totalAmt>0?catAmt/totalAmt:0;
        ProportionBarView bar=new ProportionBarView(frac,color);
        LinearLayout.LayoutParams barP=lp(-1,dp(8));barP.topMargin=dp(12);barP.bottomMargin=dp(14);
        box.addView(bar,barP);
        LinearLayout stats=new LinearLayout(this);
        bigStat(stats,"笔数",recs.size()+" 笔",INK,0.62f);
        bigStat(stats,"平均每笔",recs.isEmpty()?"—":money(catAmt/recs.size()),INK,1.19f);
        bigStat(stats,"最大一笔",recs.isEmpty()?"—":money(maxAmt),INK,1.19f);
        box.addView(stats);
        // v16.14 (owner 2026-12-26): income detail splits by ACCOUNT -
        // tappable account chips with subtotals filter the bill list
        // below (红包 detail: 微信/支付宝/... each show their own
        // 红包 bills). Rows carry their account in the sub-line too.
        final ArrayList<View> detailRows=new ArrayList<>();
        final ArrayList<String> detailRowAccs=new ArrayList<>();
        final ArrayList<String> detailRowAccIcons=new ArrayList<>();
        final ArrayList<String> detailRowCatIcons=new ArrayList<>();
        final ArrayList<String> detailRowSubsAll=new ArrayList<>();
        final ArrayList<String> detailRowSubsSel=new ArrayList<>();
        final ScrollView[] detailSv=new ScrollView[1];
        if(!byAcc.isEmpty())addAccountChips(box,type,byAcc,catAmt,detailRows,detailRowAccs,
            detailRowAccIcons,detailRowCatIcons,detailRowSubsAll,detailRowSubsSel,detailSv);
        TextView listTitle=tv("本月全部账单 · 点按可修改，长按进入删除模式",13,SUB,true);
        listTitle.setPadding(0,dp(16),0,dp(8));box.addView(listTitle);
        final GlassDialog[] dlgRef=new GlassDialog[1];
        // Blank tap exits delete mode even when the category is empty
        // (inherited mode with no rows must still be exitable).
        exitJiggleOnBlankTap(box);
        if(recs.isEmpty()){
            TextView e=tv("这个月该分类还没有账单",14,SUB,false);
            e.setGravity(Gravity.CENTER);e.setPadding(0,dp(12),0,dp(12));box.addView(e);
        }else{
            LinearLayout list=new LinearLayout(this);list.setOrientation(LinearLayout.VERTICAL);
            // v15.2: list MUST clip to the ScrollView viewport. The old
            // clipChildren=false everywhere let scrolled cards draw
            // over the dialog header/说明行/关闭 button and overlap
            // each other (owner video). The ScrollView (clipToPadding
            // true, zero padding) is the viewport clip; list/box use
            // clipToPadding=false so jiggle spill into their padding
            // is not sliced (v15.5: clipToPadding=true here was exactly
            // what cut the red × in half - it clips children at the
            // padding edge). Badge itself now sits inside the row wrap.
            list.setPadding(dp(2),dp(2),dp(2),dp(2)); // v16.72 centred rows (was right-only 4)
            list.setClipChildren(true);list.setClipToPadding(false);
            box.setClipChildren(true);box.setClipToPadding(false);
            for(Object[] rec:recs){
                final Object[] r=rec;
                final View[] rowRef=new View[1];
                // v16.19: income detail starts on 全部收入, so rows
                // are born with their account icon; expense rows keep
                // the category icon (null override).
                String rowAccKey=r[7]==null||((String)r[7]).isEmpty()?"现金":(String)r[7];
                View row=recordRow((Long)r[0],(Double)r[1],(String)r[2],(String)r[3],
                    (String)r[4],type,(String)r[6],(String)r[7],(String)r[8],false,
                    ()->{ // remove in place, stay in jiggle mode in the dialog
                        if(rowRef[0].getParent() instanceof ViewGroup)
                            ((ViewGroup)rowRef[0].getParent()).removeView(rowRef[0]);
                        refreshAll();
                    },accountIcon(rowAccKey));
                rowRef[0]=row;
                detailRows.add(row);
                detailRowAccs.add(rowAccKey);
                detailRowAccIcons.add(accountIcon(rowAccKey));
                detailRowCatIcons.add(iconOf((String)r[2],type));
                detailRowSubsAll.add(recordSubText((String)r[3],(String)r[6],(String)r[7]));
                detailRowSubsSel.add(recordSubText((String)r[3],(String)r[6],null));
                RowMeta rm=(RowMeta)row.getTag();
                rm.scope=box;
                // Owner 2026-12-26: 支出构成->流水->修改记录->取消
                // 直接回主界面了. Do NOT dismiss this detail before
                // editing: the edit sheet stacks on top, so 取消/返回
                // simply reveals this same 流水界面 underneath. Only
                // a save/delete rebuilds the detail with fresh data
                // (totals/list), still returning here, not 主界面.
                rm.onEditChanged=()->{
                    double tot=0;
                    Cursor tc=db.rawQuery("SELECT COALESCE(SUM(amount),0) FROM records"
                        +" WHERE type="+type+" AND ledger=? AND date LIKE ?",
                        new String[]{ledger(),monthKey+"%"});
                    if(tc.moveToNext())tot=tc.getDouble(0);
                    tc.close();
                    if(jiggleMode&&jiggleScope==box)exitJiggle();
                    GlassDialog old=dlgRef[0];
                    if(old!=null&&old.isShowing()){
                        old.forceDismiss=true; openDialogs.remove(old); // instant swap, no shrink+rezoom flicker
                        old.dismiss();
                    }
                    showCatDetail(type,catKey,monthKey,0,tot,color);
                };
                LinearLayout.LayoutParams rp=lp(-1,-2);rp.bottomMargin=dp(1);list.addView(row,rp);
            }
            ScrollView sv=new ScrollView(this);sv.setVerticalScrollBarEnabled(false);
            sv.setClipChildren(true);sv.setClipToPadding(true);
            sv.setOverScrollMode(View.OVER_SCROLL_NEVER);
            sv.addView(list);
            // Blank space inside the dialog exits delete mode (owner:
            // 点空白处也不会退出删除模式). Cards/badges consume their
            // own taps; only unhandled blank taps reach these.
            exitJiggleOnBlankTap(sv);
            exitJiggleOnBlankTap(list);
            int h=Math.min(dp(338),recs.size()*dp(82)+dp(8));
            detailSv[0]=sv;
            box.addView(sv,lp(-1,h));
        }
        Button close=pillButton("关闭",5);
        LinearLayout.LayoutParams cp=lp(-1,-2);cp.topMargin=dp(16);
        box.addView(pillRow(close),cp);
        fitDetailBox(box,detailSv[0]); // v16.21: 关闭 never off-screen
        GlassDialog dlg=new GlassDialog(this); dlg.setContentView(box);
        dlgRef[0]=dlg;
        // Leaving the dialog (关闭 / outside tap / back) exits delete
        // mode outright (owner 2026-12-26: 长按进入删除模式后进入支出
        // 构成,点击关闭为什么不会退出删除模式). Even when the mode was
        // inherited from the analysis page, closing the detail does
        // NOT hand it back: page wobble and red × badges all stop.
        // (Exited inside via blank tap: jiggleMode already false.)
        dlg.setOnDismissListener(d->{
            // Deferred one frame: exit work running inside dismiss()
            // blocked the frame the window disappears on, reading as
            // a hitch right after tapping 关闭.
            getWindow().getDecorView().post(()->{
                if(jiggleMode&&jiggleScope==box)exitJiggle();
            });
        });
        close.setOnClickListener(v->dlg.dismiss());
        // Adopt the inherited delete mode into the dialog: rows wobble
        // with red × badges right away, no second vibration (entering
        // already pulsed once on the page). Synchronous with show()
        // below, so the animator never sees the rows unattached.
        if(inheritJiggle&&jiggleMode){
            jiggleScope=box;
            collectExtraJiggle();
            syncJiggleBadges(false); // no badge pop competing with zoom
            startJiggleAnimator();
        }
        showPrepared(dlg,370,0.5f);
        // No post-show re-collect/re-sync: scope+badges+animator were
        // asserted synchronously above and the animator no longer
        // pauses for the zoom, so rows wobble from the first frame;
        // the extra tree walk only added entry hitch.
    }

    // v16.18 (owner 2026-12-26): tapping 今日支出/今日收入 on the
    // home summary card opens today's detail - same glass dialog,
    // stats, account chips (income), bill rows (tap edit, long-press
    // jiggle delete) and close pill as category detail.
    void showTodayDetail(final int type){
        final String today=todayStr();
        final boolean inheritJiggle=jiggleMode;
        ArrayList<Object[]> recs=new ArrayList<>();
        double sumAmt=0,maxAmt=0;
        java.util.LinkedHashMap<String,Double> byAcc=new java.util.LinkedHashMap<>();
        Cursor c=db.rawQuery("SELECT id,amount,category,note,date,time,account,tags FROM records"
            +" WHERE type="+type+" AND ledger=? AND date=? ORDER BY "+ORDER_MANUAL,
            new String[]{ledger(),today});
        while(c.moveToNext()){
            Object[] rec={c.getLong(0),c.getDouble(1),c.getString(2),c.getString(3),
                c.getString(4),type,c.getString(5),c.getString(6),c.getString(7)};
            recs.add(rec);sumAmt+=c.getDouble(1);
            if(c.getDouble(1)>maxAmt)maxAmt=c.getDouble(1);
            String acc=c.getString(6)==null||c.getString(6).isEmpty()?"现金":c.getString(6);
            Double prev=byAcc.get(acc);byAcc.put(acc,(prev==null?0:prev)+c.getDouble(1));
        }
        c.close();
        final double totalAmt=sumAmt;
        int color=type==1?GREEN:RED;
        LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(24),dp(22),dp(24),dp(20));
        LinearLayout titleRow=new LinearLayout(this);titleRow.setGravity(Gravity.CENTER_VERTICAL);
        View dot=new View(this);dot.setBackground(glassTint(color,60));
        LinearLayout.LayoutParams dotP=lp(dp(14),dp(14));dotP.rightMargin=dp(8);
        titleRow.addView(dot,dotP);
        titleRow.addView(iconView(type==1?"__line_star__":"__line_money__",20,true),lp(dp(34),dp(34)));
        TextView title=tv("今日"+(type==1?"收入":"支出")+"详情",18,INK,true);
        title.setPadding(dp(8),0,0,0);titleRow.addView(title,lpw(1));
        box.addView(titleRow);
        TextView big=tv(money(totalAmt),30,color,true);
        big.setPadding(0,dp(10),0,dp(2));box.addView(big);
        box.addView(tv(dayLabel(today)+" · 共 "+recs.size()+" 笔",13,SUB,false));
        LinearLayout stats=new LinearLayout(this);
        stats.setPadding(0,dp(14),0,0);
        bigStat(stats,"笔数",recs.size()+" 笔",INK,0.62f);
        bigStat(stats,"平均每笔",recs.isEmpty()?"—":money(totalAmt/recs.size()),INK,1.19f);
        bigStat(stats,"最大一笔",recs.isEmpty()?"—":money(maxAmt),INK,1.19f);
        box.addView(stats);
        final ArrayList<View> detailRows=new ArrayList<>();
        final ArrayList<String> detailRowAccs=new ArrayList<>();
        final ArrayList<String> detailRowAccIcons=new ArrayList<>();
        final ArrayList<String> detailRowCatIcons=new ArrayList<>();
        final ArrayList<String> detailRowSubsAll=new ArrayList<>();
        final ArrayList<String> detailRowSubsSel=new ArrayList<>();
        final ScrollView[] detailSv=new ScrollView[1];
        if(!byAcc.isEmpty())addAccountChips(box,type,byAcc,totalAmt,detailRows,detailRowAccs,
            detailRowAccIcons,detailRowCatIcons,detailRowSubsAll,detailRowSubsSel,detailSv);
        TextView listTitle=tv("今日全部账单 · 点按可修改，长按进入删除模式",13,SUB,true);
        listTitle.setPadding(0,dp(16),0,dp(8));box.addView(listTitle);
        final GlassDialog[] dlgRef=new GlassDialog[1];
        exitJiggleOnBlankTap(box);
        if(recs.isEmpty()){
            TextView e=tv(type==1?"今日还没有收入":"今日还没有支出",14,SUB,false);
            e.setGravity(Gravity.CENTER);e.setPadding(0,dp(12),0,dp(12));box.addView(e);
        }else{
            LinearLayout list=new LinearLayout(this);list.setOrientation(LinearLayout.VERTICAL);
            list.setPadding(dp(2),dp(2),dp(2),dp(2)); // v16.72 centred rows (was right-only 4)
            list.setClipChildren(true);list.setClipToPadding(false);
            box.setClipChildren(true);box.setClipToPadding(false);
            for(Object[] rec:recs){
                final Object[] r=rec;
                final View[] rowRef=new View[1];
                // v16.19: income detail starts on 全部收入, so rows
                // are born with their account icon; expense rows keep
                // the category icon (null override).
                String rowAccKey=r[7]==null||((String)r[7]).isEmpty()?"现金":(String)r[7];
                View row=recordRow((Long)r[0],(Double)r[1],(String)r[2],(String)r[3],
                    (String)r[4],type,(String)r[6],(String)r[7],(String)r[8],false,
                    ()->{
                        if(rowRef[0].getParent() instanceof ViewGroup)
                            ((ViewGroup)rowRef[0].getParent()).removeView(rowRef[0]);
                        refreshAll();
                    },accountIcon(rowAccKey));
                rowRef[0]=row;
                detailRows.add(row);
                detailRowAccs.add(rowAccKey);
                detailRowAccIcons.add(accountIcon(rowAccKey));
                detailRowCatIcons.add(iconOf((String)r[2],type));
                detailRowSubsAll.add(recordSubText((String)r[3],(String)r[6],(String)r[7]));
                detailRowSubsSel.add(recordSubText((String)r[3],(String)r[6],null));
                RowMeta rm=(RowMeta)row.getTag();
                rm.scope=box;
                rm.onEditChanged=()->{
                    if(jiggleMode&&jiggleScope==box)exitJiggle();
                    GlassDialog old=dlgRef[0];
                    if(old!=null&&old.isShowing()){
                        old.forceDismiss=true; openDialogs.remove(old);
                        old.dismiss();
                    }
                    showTodayDetail(type);
                };
                LinearLayout.LayoutParams rp=lp(-1,-2);rp.bottomMargin=dp(1);list.addView(row,rp);
            }
            ScrollView sv=new ScrollView(this);sv.setVerticalScrollBarEnabled(false);
            sv.setClipChildren(true);sv.setClipToPadding(true);
            sv.setOverScrollMode(View.OVER_SCROLL_NEVER);
            sv.addView(list);
            exitJiggleOnBlankTap(sv);
            exitJiggleOnBlankTap(list);
            int h=Math.min(dp(338),recs.size()*dp(82)+dp(8));
            detailSv[0]=sv;
            box.addView(sv,lp(-1,h));
        }
        Button close=pillButton("关闭",5);
        LinearLayout.LayoutParams cp=lp(-1,-2);cp.topMargin=dp(16);
        box.addView(pillRow(close),cp);
        fitDetailBox(box,detailSv[0]); // v16.21: 关闭 never off-screen
        GlassDialog dlg=new GlassDialog(this); dlg.setContentView(box);
        dlgRef[0]=dlg;
        dlg.setOnDismissListener(d->{
            getWindow().getDecorView().post(()->{
                if(jiggleMode&&jiggleScope==box)exitJiggle();
            });
        });
        close.setOnClickListener(v->dlg.dismiss());
        if(inheritJiggle&&jiggleMode){
            jiggleScope=box;
            collectExtraJiggle();
            syncJiggleBadges(false);
            startJiggleAnimator();
        }
        showPrepared(dlg,370,0.5f);
    }
    // Donut ring: EVERY category shows its percentage - big slices inside
    // the ring in white, small slices outside with a leader line in the
    // category colour (previously <4% slices showed nothing). Tapping a
    // colour segment (or its outside label) highlights it and opens that
    // category's glass detail window.
    class DonutView extends View{
        ArrayList<Float> vals;ArrayList<Integer> cols;ArrayList<String> names;
        int type;String monthKey,center,sub;double totalAmt;float prog=0;int sel=-1;
        DonutView(ArrayList<Float> v,ArrayList<Integer> c,ArrayList<String> n,int type,
                  String monthKey,double totalAmt,String center,String sub){
            super(MainActivity.this);vals=v;cols=c;names=n;this.type=type;
            this.monthKey=monthKey;this.totalAmt=totalAmt;this.center=center;this.sub=sub;
            setClickable(true);
            ValueAnimator a=ValueAnimator.ofFloat(0,1);a.setDuration(550);a.setInterpolator(new DecelerateInterpolator());
            a.addUpdateListener(an->{prog=(Float)an.getAnimatedValue();invalidate();});postDelayed(()->a.start(),60);}
        protected void onMeasure(int wSpec,int hSpec){
            int w=MeasureSpec.getSize(wSpec),h=MeasureSpec.getSize(hSpec);
            int size=Math.min(w>0?w:dp(246),h>0?h:dp(246));
            setMeasuredDimension(size,size); // always a true square, ring can never stretch into an ellipse
        }
        float ringR(){return Math.min(getWidth(),getHeight())/2f-dp(27)/2f-dp(36);}
        public boolean onTouchEvent(MotionEvent e){
            if(e.getAction()!=MotionEvent.ACTION_UP)return true;
            float total=0;for(float v:vals)total+=v; if(total<=0)return true;
            float cx=getWidth()/2f,cy=getHeight()/2f;
            float dx=e.getX()-cx,dy=e.getY()-cy;
            float dist=(float)Math.sqrt(dx*dx+dy*dy);
            float r=ringR(),stroke=dp(27);
            // Accept taps on the ring itself and on the outside labels.
            if(dist<r-stroke/2f-dp(8)||dist>r+stroke/2f+dp(34))return true;
            double ang=Math.toDegrees(Math.atan2(dy,dx))+90; // 0 = top, clockwise
            if(ang<0)ang+=360;
            float acc=0;
            for(int i=0;i<vals.size();i++){
                float sweep=vals.get(i)/total*360f;
                if(ang>=acc&&ang<acc+sweep){
                    sel=i;invalidate();
                    final int idx=i;
                    postDelayed(()->{sel=-1;invalidate();
                        showCatDetail(type,names.get(idx),monthKey,vals.get(idx),totalAmt,cols.get(idx));},140);
                    return true;
                }
                acc+=sweep;
            }
            return true;
        }
        protected void onDraw(Canvas canvas){
            float total=0;for(float v:vals)total+=v; if(total<=0)return;
            float cx=getWidth()/2f, cy=getHeight()/2f;
            float stroke=dp(27), r=ringR();
            RectF rect=new RectF(cx-r,cy-r,cx+r,cy+r);
            Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(stroke);p.setStrokeCap(Paint.Cap.BUTT);
            p.setColor(0x1F86868B); canvas.drawArc(rect,0,360,false,p); // faint track
            float start=-90f;
            for(int i=0;i<vals.size();i++){
                float frac=vals.get(i)/total, sweep=frac*360f*prog;
                p.setColor(cols.get(i));p.setStrokeWidth(stroke);
                canvas.drawArc(rect,start,Math.max(0f,sweep-(vals.size()>1?1.6f:0f)),false,p);
                start+=frac*360f*prog;
            }
            if(sel>=0&&sel<vals.size()){ // tapped segment pops out wider
                float acc=-90f;
                for(int i=0;i<sel;i++)acc+=vals.get(i)/total*360f;
                p.setColor(cols.get(sel));p.setStrokeWidth(stroke+dp(8));
                canvas.drawArc(rect,acc,Math.max(0f,vals.get(sel)/total*360f-1.6f),false,p);
            }
            if(prog>0.85f){
                Paint pp=new Paint(Paint.ANTI_ALIAS_FLAG);
                pp.setTypeface(Typeface.DEFAULT_BOLD);
                Paint leader=new Paint(Paint.ANTI_ALIAS_FLAG);
                leader.setStyle(Paint.Style.STROKE);leader.setStrokeWidth(dp(1.2f));
                float a=-90f,prevOutsideMid=-999f;
                for(int i=0;i<vals.size();i++){
                    float frac=vals.get(i)/total, mid=a+frac*180f;
                    double rad=Math.toRadians(mid);
                    float cos=(float)Math.cos(rad),sin=(float)Math.sin(rad);
                    String label=pctStr(frac);
                    if(frac>=0.045f){
                        pp.setColor(Color.WHITE);pp.setTextSize(dp(11));
                        pp.setTextAlign(Paint.Align.CENTER);
                        Paint.FontMetrics fm=pp.getFontMetrics();
                        canvas.drawText(label,cx+cos*r,cy+sin*r-(fm.ascent+fm.descent)/2f,pp);
                    }else{
                        // Small slice: label outside the ring + leader line,
                        // staggered outward when neighbours are close.
                        float labelR=r+stroke/2f+dp(13);
                        if(Math.abs(mid-prevOutsideMid)<20f)labelR+=dp(13);
                        prevOutsideMid=mid;
                        float x1=cx+cos*(r+stroke/2f+dp(2)),y1=cy+sin*(r+stroke/2f+dp(2));
                        float lx=cx+cos*labelR,ly=cy+sin*labelR;
                        leader.setColor(cols.get(i));
                        canvas.drawLine(x1,y1,lx-cos*dp(3),ly-sin*dp(3),leader);
                        pp.setColor(cols.get(i));pp.setTextSize(dp(10.5f));
                        pp.setTextAlign(cos>0.35f?Paint.Align.LEFT
                            :cos<-0.35f?Paint.Align.RIGHT:Paint.Align.CENTER);
                        Paint.FontMetrics fm=pp.getFontMetrics();
                        canvas.drawText(label,lx,ly-(fm.ascent+fm.descent)/2f,pp);
                    }
                    a+=frac*360f;
                }
            }
            Paint tp=new Paint(Paint.ANTI_ALIAS_FLAG);tp.setTextAlign(Paint.Align.CENTER);
            tp.setColor(SUB);tp.setTextSize(dp(12));
            canvas.drawText(sub,cx,cy-dp(8),tp);
            tp.setColor(INK);tp.setTextSize(dp(22));tp.setTypeface(Typeface.DEFAULT_BOLD);
            Paint.FontMetrics fm=tp.getFontMetrics();
            canvas.drawText(center,cx,cy+dp(10)-(fm.ascent+fm.descent)/2f,tp);
        }
    }
    // Chart labels: always the real amount, two decimals, never rounded/abbreviated
    String shortMoney(float v){
        return String.format(Locale.CHINA,"%.2f",v);
    }
    class BarChartView extends View{
        float[] vals;int color;float prog=0;String[] labels=null;
        BarChartView(float[] v,int c){super(MainActivity.this);vals=v;color=c;
            ValueAnimator a=ValueAnimator.ofFloat(0,1);a.setDuration(550);a.setInterpolator(new DecelerateInterpolator());
            a.addUpdateListener(an->{prog=(Float)an.getAnimatedValue();invalidate();});postDelayed(()->a.start(),60);}
        protected void onDraw(Canvas canvas){
            float max=0,sum=0;int nz=0,maxIdx=0;
            for(int i=0;i<vals.length;i++){if(vals[i]>max){max=vals[i];maxIdx=i;}sum+=vals[i];if(vals[i]>0)nz++;}
            if(max<=0)return;
            float avg=nz>0?sum/nz:0;
            float w=getWidth(),h=getHeight(),base=h-dp(24),top=dp(26),left=dp(52),right=w-dp(6);
            float plotW=right-left, plotH=base-top;
            Paint grid=new Paint(Paint.ANTI_ALIAS_FLAG);grid.setColor(0x2E86868B);grid.setStrokeWidth(dp(1));
            Paint tp=new Paint(Paint.ANTI_ALIAS_FLAG);tp.setColor(SUB);tp.setTextSize(dp(9));tp.setTextAlign(Paint.Align.RIGHT);
            // y gridlines + value scale (0 / 50% / 100% of max)
            for(int g=0;g<=2;g++){
                float y=base-plotH*g/2f;
                canvas.drawLine(left,y,right,y,grid);
                canvas.drawText(shortMoney(max*g/2f),left-dp(4),y+dp(3),tp);
            }
            Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
            Paint dl=new Paint(Paint.ANTI_ALIAS_FLAG);dl.setColor(SUB);dl.setTextSize(dp(9));dl.setTextAlign(Paint.Align.CENTER);
            Paint vl=new Paint(Paint.ANTI_ALIAS_FLAG);vl.setColor(INK);vl.setTextSize(dp(9));
            vl.setTypeface(Typeface.DEFAULT_BOLD);vl.setTextAlign(Paint.Align.CENTER);
            float slot=plotW/vals.length,bw=Math.max(dp(3),slot*0.58f);
            for(int i=0;i<vals.length;i++){
                float bh=plotH*(vals[i]/max)*prog;
                float x=left+i*slot+(slot-bw)/2;
                if(vals[i]>0){
                    // glassy vertical gradient bar, highest day in orange
                    int c1=i==maxIdx?0xFFFF9F0A:color;
                    p.setShader(new LinearGradient(0,base-bh,0,base,
                        new int[]{0xE6000000|(c1&0x00FFFFFF),0x80000000|(c1&0x00FFFFFF)},null,Shader.TileMode.CLAMP));
                    canvas.drawRoundRect(new RectF(x,base-bh,x+bw,base),bw/2,bw/2,p);
                    // value label on peaks: highest day + any day >= 60% of max
                    if(i==maxIdx||vals[i]>=max*0.6f){
                        String lab=shortMoney(vals[i]);float half=vl.measureText(lab)/2;
                        float lx=Math.max(left+half,Math.min(right-half,x+bw/2));
                        canvas.drawText(lab,lx,base-bh-dp(4),vl);}
                }
                // Month view: a bar + small tick for EVERY day, but only
                // sparse date labels (1 / 5 / 10 / ... / month-end, plus
                // the highest day in orange) so 28-31 numbers never crowd
                // together, while the month's shape stays readable.
                float cx2=left+i*slot+slot/2;
                boolean sparse=vals.length>12&&(i==0||(i+1)%5==0||i==vals.length-1);
                canvas.drawLine(cx2,base,cx2,base+(sparse||i==maxIdx?dp(5):dp(3)),grid);
                if(labels!=null){
                    if(vals.length>12){
                        if(i==maxIdx){
                            dl.setTextSize(dp(9.5f)); dl.setColor(0xFFFF9F0A);
                            dl.setTypeface(Typeface.DEFAULT_BOLD);
                            float half=dl.measureText(labels[i])/2;
                            canvas.drawText(labels[i],
                                Math.max(left+half,Math.min(right-half,cx2)),h-dp(6),dl);
                            dl.setColor(SUB); dl.setTypeface(Typeface.DEFAULT);
                        }else if(sparse&&Math.abs(i-maxIdx)>2){
                            dl.setTextSize(dp(9.5f));
                            float half=dl.measureText(labels[i])/2;
                            canvas.drawText(labels[i],
                                Math.max(left+half,Math.min(right-half,cx2)),h-dp(6),dl);
                        }
                    }else{
                        dl.setTextSize(dp(9));
                        canvas.drawText(labels[i],cx2,h-dp(8),dl);
                    }
                }else{
                    dl.setTextSize(dp(9));
                    canvas.drawText(""+(i+1),cx2,h-dp(6),dl);
                }
            }
            // highest-day marker
            float mx=left+maxIdx*slot+slot/2;
            Paint mp=new Paint(Paint.ANTI_ALIAS_FLAG);mp.setColor(0xFFFF9F0A);mp.setTextSize(dp(10));
            mp.setTypeface(Typeface.DEFAULT_BOLD);mp.setTextAlign(Paint.Align.CENTER);
            String maxLab="★最高"+(labels!=null&&maxIdx<labels.length?" "+labels[maxIdx]:"");
            float mHalf=mp.measureText(maxLab)/2;
            canvas.drawText(maxLab,Math.max(left+mHalf,Math.min(right-mHalf,mx)),dp(12),mp);
        }
    }
    // Weekly income vs expense dual bars with value labels
    class DualBarView extends View{
        float[] exp,inc;String[] labels;float prog=0;
        DualBarView(float[] e,float[] i,String[] l){super(MainActivity.this);exp=e;inc=i;labels=l;
            ValueAnimator a=ValueAnimator.ofFloat(0,1);a.setDuration(550);a.setInterpolator(new DecelerateInterpolator());
            a.addUpdateListener(an->{prog=(Float)an.getAnimatedValue();invalidate();});postDelayed(()->a.start(),60);}
        protected void onDraw(Canvas canvas){
            float max=0;for(float v:exp)max=Math.max(max,v);for(float v:inc)max=Math.max(max,v);
            if(max<=0)return;
            float w=getWidth(),h=getHeight(),base=h-dp(24),top=dp(24);
            float plotH=base-top;
            Paint grid=new Paint(Paint.ANTI_ALIAS_FLAG);grid.setColor(0x2E86868B);grid.setStrokeWidth(dp(1));
            canvas.drawLine(0,base,w,base,grid);
            canvas.drawLine(0,base-plotH/2,w,base-plotH/2,grid);
            Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
            Paint vl=new Paint(Paint.ANTI_ALIAS_FLAG);vl.setTextSize(dp(9));vl.setTypeface(Typeface.DEFAULT_BOLD);vl.setTextAlign(Paint.Align.CENTER);
            Paint dl=new Paint(Paint.ANTI_ALIAS_FLAG);dl.setColor(SUB);dl.setTextSize(dp(10));dl.setTextAlign(Paint.Align.CENTER);
            float slot=w/exp.length,bw=Math.min(dp(22),slot*0.30f);
            for(int i=0;i<exp.length;i++){
                float cx=i*slot+slot/2;
                float eh=plotH*(exp[i]/max)*prog, ih=plotH*(inc[i]/max)*prog;
                if(exp[i]>0){p.setShader(new LinearGradient(0,base-eh,0,base,new int[]{0xE6FF453A,0x80FF453A},null,Shader.TileMode.CLAMP));
                    canvas.drawRoundRect(new RectF(cx-bw-dp(2),base-eh,cx-dp(2),base),bw/2,bw/2,p);
                    vl.setColor(RED);canvas.drawText(shortMoney(exp[i]),cx-bw/2-dp(2),base-eh-dp(4),vl);}
                if(inc[i]>0){p.setShader(new LinearGradient(0,base-ih,0,base,new int[]{0xE630D158,0x8030D158},null,Shader.TileMode.CLAMP));
                    canvas.drawRoundRect(new RectF(cx+dp(2),base-ih,cx+bw+dp(2),base),bw/2,bw/2,p);
                    vl.setColor(GREEN);canvas.drawText(shortMoney(inc[i]),cx+bw/2+dp(2),base-ih-dp(4),vl);}
                canvas.drawText(labels[i],cx,h-dp(8),dl);
            }
        }
    }
    // Category columns with amount + percentage on top
    class CategoryBarView extends View{
        ArrayList<Float> vals;ArrayList<Integer> cols;ArrayList<String> names;float total,prog=0;
        CategoryBarView(ArrayList<Float> v,ArrayList<Integer> c,ArrayList<String> n,float t){
            super(MainActivity.this);vals=v;cols=c;names=n;total=t;
            ValueAnimator a=ValueAnimator.ofFloat(0,1);a.setDuration(550);a.setInterpolator(new DecelerateInterpolator());
            a.addUpdateListener(an->{prog=(Float)an.getAnimatedValue();invalidate();});postDelayed(()->a.start(),60);}
        protected void onDraw(Canvas canvas){
            if(vals.isEmpty()||total<=0)return;
            float max=0;for(float v:vals)max=Math.max(max,v);if(max<=0)return;
            float w=getWidth(),h=getHeight(),base=h-dp(26),top=dp(34);
            float plotH=base-top;
            Paint grid=new Paint(Paint.ANTI_ALIAS_FLAG);grid.setColor(0x2E86868B);grid.setStrokeWidth(dp(1));
            canvas.drawLine(0,base,w,base,grid);
            Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
            Paint vl=new Paint(Paint.ANTI_ALIAS_FLAG);vl.setColor(INK);vl.setTextSize(dp(9));
            vl.setTypeface(Typeface.DEFAULT_BOLD);vl.setTextAlign(Paint.Align.CENTER);
            Paint pl=new Paint(Paint.ANTI_ALIAS_FLAG);pl.setColor(SUB);pl.setTextSize(dp(9));pl.setTextAlign(Paint.Align.CENTER);
            Paint dl=new Paint(Paint.ANTI_ALIAS_FLAG);dl.setColor(SUB);dl.setTextSize(dp(10));dl.setTextAlign(Paint.Align.CENTER);
            float slot=w/vals.size(),bw=Math.min(dp(30),slot*0.55f);
            for(int i=0;i<vals.size();i++){
                float bh=plotH*(vals.get(i)/max)*prog;
                float cx=i*slot+slot/2;
                int c1=cols.get(i);
                p.setShader(new LinearGradient(0,base-bh,0,base,
                    new int[]{0xE6000000|(c1&0x00FFFFFF),0x80000000|(c1&0x00FFFFFF)},null,Shader.TileMode.CLAMP));
                canvas.drawRoundRect(new RectF(cx-bw/2,base-bh,cx+bw/2,base),bw/2,bw/2,p);
                canvas.drawText(shortMoney(vals.get(i)),cx,base-bh-dp(14),vl);
                canvas.drawText(String.format(Locale.CHINA,"%.2f%%",vals.get(i)/total*100),cx,base-bh-dp(4),pl);
                canvas.drawText(names.get(i),cx,h-dp(10),dl);
            }
        }
    }


    // ---------- Query ----------
    // Full-bleed horizontal chip row. The page has 20dp side padding, so
    // a plain HorizontalScrollView inside it clips chips at an invisible
    // wall 20dp in from the screen edge - a chip (红包 etc.) sliding left
    // visibly lost a chunk before reaching the edge (owner video,
    // 2026-12-26), helped by the scroll view's edge fading. Fix: stretch
    // the scroller edge-to-edge with negative margins cancelling the page
    // padding, put the 20dp inset inside the scrolling content instead
    // (clipToPadding=false so chips travel through it), and turn the
    // fading edge + overscroll glow off. Chips now only enter/leave at
    // the real screen edge, whole and unfaded.
    HorizontalScrollView chipScroller(LinearLayout box,int topPad){
        box.setPadding(dp(20),dp(topPad),dp(12),dp(2));
        box.setClipChildren(false);box.setClipToPadding(false);
        HorizontalScrollView hs=new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        hs.setHorizontalFadingEdgeEnabled(false);
        hs.setFadingEdgeLength(0);
        hs.setOverScrollMode(View.OVER_SCROLL_NEVER);
        hs.setClipChildren(true);hs.setClipToPadding(false);
        hs.addView(box);
        LinearLayout.LayoutParams p=lp(-1,-2);
        p.leftMargin=-dp(20);p.rightMargin=-dp(20);
        hs.setLayoutParams(p);
        return hs;
    }
    void buildQueryPage(){
        LinearLayout page=pages[2];
        page.addView(header("查询","追溯任意时间的每一笔",false));
        EditText search=new EditText(this);search.setHint("搜索备注、分类、金额或账户");
        search.setTextSize(15);if(darkTheme())search.setHintTextColor(0xFFFFFFFF); // v17.44 night+pixel search hint white on dark tile
        search.setBackground(glass(20).asCard());search.setElevation(0);search.setPadding(dp(44),dp(13),dp(16),dp(13)); // v17.49 room for line magnifier, all themes
        search.setSingleLine(true);
        search.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int a,int b,int c){}
            public void onTextChanged(CharSequence s,int a,int b,int c){qText=s.toString().trim();refreshQuery();}
            public void afterTextChanged(Editable s){}
        });
        FrameLayout searchWrap=new FrameLayout(this);
        searchWrap.addView(search,new FrameLayout.LayoutParams(-1,-2));
        LineIconView searchIcon=new LineIconView("__line_search__");
        searchIcon.setLineColor(darkTheme()?0xFFFFFFFF:SUB);searchIcon.setClickable(false);
        FrameLayout.LayoutParams ip=new FrameLayout.LayoutParams(dp(20),dp(20));
        ip.leftMargin=dp(16);ip.gravity=Gravity.CENTER_VERTICAL;searchWrap.addView(searchIcon,ip);
        LinearLayout.LayoutParams sp=lp(-1,-2);sp.topMargin=dp(18);page.addView(searchWrap,sp);
        // type segmented
        qTypeBox=new LinearLayout(this);qTypeBox.setOrientation(LinearLayout.VERTICAL);
        // v17.21: page clips children to their bounds, so the
        // enlarged drag pill was cut flat at the segment box edge
        // (放大效果没出来). Expand qTypeBox bounds with padding and
        // cancel it with negative margins - layout/visual position
        // unchanged, but the pill can overflow ~16dp each side.
        // translationZ lifts it over search/chips while overflowing.
        qTypeBox.setPadding(dp(26),dp(26),dp(26),dp(26));
        qTypeBox.setClipChildren(false);qTypeBox.setClipToPadding(false);
        qTypeBox.setTranslationZ(dp(12));
        LinearLayout.LayoutParams tp=lp(-1,-2);
        tp.topMargin=dp(12)-dp(26);tp.bottomMargin=-dp(26);
        tp.leftMargin=-dp(26);tp.rightMargin=-dp(26);
        page.addView(qTypeBox,tp);
        paintTypeSeg();
        // quick range chips
        LinearLayout rangeBox=new LinearLayout(this);
        String[] ranges={"全部时间","本月","上月","今年","去年","自定义"};
        qRangeChips.clear();
        for(String r:ranges){
            TextView chip=chip(r,r.equals(qRange));
            chip.setOnClickListener(v->{hapticTick();applyRange(r);});
            qRangeChips.add(chip);
            rangeBox.addView(chip);
        }
        page.addView(chipScroller(rangeBox,12));
        // category chips
        qChipBox=new LinearLayout(this);
        page.addView(chipScroller(qChipBox,10));
        paintCatChips();
        // account chips: 现金/微信/支付宝/银行卡/校园卡/其他账户 + any
        // account the owner added or that exists in old records
        qAccBox=new LinearLayout(this);
        page.addView(chipScroller(qAccBox,10));
        paintAccChips();
        qSummary=tv("",14,INK,true);qSummary.setPadding(dp(2),dp(16),0,dp(4));page.addView(qSummary);
        qResultBox=new LinearLayout(this);qResultBox.setOrientation(LinearLayout.VERTICAL);
        qResultBox.setClipChildren(true);qResultBox.setClipToPadding(false); // v15.3
        page.addView(qResultBox);
    }
    TextView chip(String s,boolean sel){
        TextView t=tv(s,13,sel?capTextColor(CAP_CHIP):capTextColor(CAP_UNSEL),sel);t.setGravity(Gravity.CENTER);
        t.setBackground(sel?capTint(CAP_CHIP,20):capGlass(CAP_UNSEL,20));t.setElevation(0);t.setIncludeFontPadding(false);t.setPadding(dp(6),0,dp(6),0); // v17.46 query range chips uniform size all themes
        LinearLayout.LayoutParams p=lp(dp(76),dp(36));p.rightMargin=dp(8);t.setLayoutParams(p);pressAnim(t);return t;
    }
    // v13.7: capsule with a real leading icon - 微信/支付宝 show their
    // brand PNG (owner: 记一笔/修改记录账户胶囊只有¥没有图标), other
    // accounts/categories keep their emoji. Same glass capsule styling.
    View chipView(String icon,String label,boolean sel){return chipView(icon,label,sel,CAP_CHIP);}
    View chipView(String icon,String label,boolean sel,int group){
        LinearLayout box=new LinearLayout(this);
        box.setOrientation(LinearLayout.HORIZONTAL);box.setGravity(Gravity.CENTER);
        box.setBackground(sel?capTint(group,20):capGlass(CAP_UNSEL,20));box.setElevation(0);
        box.setPadding(dp(13),0,dp(15),0);box.setMinimumWidth(dp(80)); // v17.46 same height/min-width as icon chips, all themes
        LinearLayout.LayoutParams p=lp(-2,dp(36));p.rightMargin=dp(8);box.setLayoutParams(p);
        if(icon!=null&&!icon.isEmpty()){
            View ic=iconView(icon,13);
            if(sel&&ic instanceof LineIconView)
                ((LineIconView)ic).setLineColor(capTextColor(group));
            LinearLayout.LayoutParams icLp=new LinearLayout.LayoutParams(dp(20),dp(20));
            icLp.rightMargin=dp(6);icLp.gravity=Gravity.CENTER_VERTICAL;
            box.addView(ic,icLp);
        }
        TextView t=tv(label,13,sel?capTextColor(group):capTextColor(CAP_UNSEL),sel);t.setGravity(Gravity.CENTER);t.setIncludeFontPadding(false);
        t.setSingleLine(true);box.addView(t);
        pressAnim(box);return box;
    }
    void paintTypeSeg(){
        qTypeBox.removeAllViews();
        int sel=qType==-1?0:(qType==0?1:2);
        qTypeBox.setClipChildren(false);qTypeBox.setClipToPadding(false);
        qTypeBox.addView(makeSegment(new String[]{"全部","支出","收入"},sel,
            new int[]{CAP_SEL,CAP_EXPENSE,CAP_INCOME},idx->{
                int v=idx==0?-1:(idx==1?0:1); int dir=idx>sel?1:-1;
                qType=v; paintCatChips(); paintAccChips();
                crossFadeContent(qResultBox,dir,()->refreshQuery());
            },true),lp(-1,-2));
    }
    void paintCatChips(){
        qChipBox.removeAllViews();
        // [category,type] pairs: current categories first, then legacy
        // categories that actually exist in old records (其他收入 / 红包 /
        // 转账红包 / 微信 / 支付宝 ...), otherwise those records could
        // never be filtered by category in 查询. Known legacy income
        // categories are always offered on the income side.
        ArrayList<Object[]> cats=new ArrayList<>();
        cats.add(new Object[]{"全部",-1});
        java.util.HashSet<String> seen=new java.util.HashSet<>();
        if(qType!=1)for(String c:CATS)if(seen.add(c))cats.add(new Object[]{c,0});
        if(qType!=0){
            for(String c:IN_CATS)if(seen.add(c))cats.add(new Object[]{c,1});
            for(String c:new String[]{"微信","支付宝"}) // v17.80 红包合并转账红包
                if(seen.add(c))cats.add(new Object[]{c,1});
        }
        if(db!=null){
            String sql="SELECT DISTINCT category,type FROM records WHERE ledger=?"
                +(qType>=0?" AND type="+qType:"")+" ORDER BY type,category";
            Cursor cur=db.rawQuery(sql,new String[]{ledger()});
            while(cur.moveToNext()){
                String c=normCat(cur.getString(0)); if("转账红包".equals(c))c="红包"; // v17.80 merge
                if(c!=null&&!c.isEmpty()&&seen.add(c))
                    cats.add(new Object[]{c,cur.getInt(1)});
            }
            cur.close();
        }
        boolean qCatOk=false;
        for(Object[] e:cats)if(e[0].equals(qCat))qCatOk=true;
        if(!qCatOk)qCat="全部";
        for(Object[] e:cats){
            final String c=(String)e[0]; final int t=(Integer)e[1];
            View chip=c.equals("全部")?chipView(null,"全部分类",c.equals(qCat))
                :chipView(iconOf(c,t==1?1:0),c,c.equals(qCat));
            chip.setOnClickListener(v->{hapticTick();qCat=c;paintCatChips();refreshQuery();});
            qChipBox.addView(chip);
        }
    }
    void paintAccChips(){
        if(qAccBox==null)return;
        // keep horizontal scroll position across repaint so a tapped chip
        // at the end of the row does not jump back to the start
        final HorizontalScrollView hs=qAccBox.getParent() instanceof HorizontalScrollView
            ?(HorizontalScrollView)qAccBox.getParent():null;
        final int sx=hs!=null?hs.getScrollX():0;
        qAccBox.removeAllViews();
        // [key,label,icon]: records store the account key, label is the
        // (possibly renamed) display name
        ArrayList<String[]> accs=new ArrayList<>();
        accs.add(new String[]{"全部账户","全部账户",""});
        java.util.HashSet<String> seen=new java.util.HashSet<>();
        // 校园卡没有收入 (owner, 2026-12-25): on the income side hide it
        // from the account filter, unless an old income record actually
        // sits on it - then it must stay filterable. 其他账户 IS an
        // income account now (owner asked to add it, with own remark).
        java.util.HashSet<String> incomeAccs=new java.util.HashSet<>();
        if(qType==1&&db!=null){
            Cursor ic=db.rawQuery(
                "SELECT DISTINCT account FROM records WHERE ledger=? AND type=1",
                new String[]{ledger()});
            while(ic.moveToNext()){String k=ic.getString(0);if(k!=null)incomeAccs.add(k);}
            ic.close();
        }
        for(Account a:loadAccounts()){
            if(qType==1&&a.key.equals("校园卡")
                    &&!incomeAccs.contains(a.key))continue;
            if(seen.add(a.key))accs.add(new String[]{a.key,a.name,a.icon});
        }
        if(db!=null){
            Cursor cur=db.rawQuery(
                "SELECT DISTINCT account FROM records WHERE ledger=? ORDER BY account",
                new String[]{ledger()});
            while(cur.moveToNext()){
                String k=cur.getString(0);
                if(qType==1&&k!=null&&k.equals("校园卡")
                        &&!incomeAccs.contains(k))continue;
                if(k!=null&&!k.isEmpty()&&seen.add(k)){
                    String icon="__line_wallet__";
                    for(int i=0;i<ACCOUNTS.length;i++)
                        if(ACCOUNTS[i].equals(k))icon=ACCOUNT_ICONS[i];
                    accs.add(new String[]{k,k,icon});
                }
            }
            cur.close();
        }
        boolean ok=false;
        for(String[] e:accs)if(e[0].equals(qAccount))ok=true;
        if(!ok)qAccount="全部账户";
        for(String[] e:accs){
            final String key=e[0];
            View chip=key.equals("全部账户")?chipView(null,"全部账户",key.equals(qAccount))
                :chipView(e[2],e[1],key.equals(qAccount));
            chip.setOnClickListener(v->{hapticTick();qAccount=key;paintAccChips();refreshQuery();});
            qAccBox.addView(chip);
        }
        if(hs!=null&&sx>0)hs.post(()->hs.scrollTo(sx,0));
    }
    // Restyle range chips in place (no rebuild, so the horizontal scroll
    // position stays put): selected = blue glass + white bold text,
    // unselected = clear glass + dark text. Previously chips were built
    // once with sel=false and never repainted, so taps never changed colour.
    void paintRangeChips(){
        for(TextView chip:qRangeChips){
            boolean sel=chip.getText().toString().equals(qRange);
            chip.setTextColor(sel?capTextColor(CAP_CHIP):capTextColor(CAP_UNSEL));
            chip.setTypeface(sel?Typeface.create("sans-serif-medium",Typeface.BOLD):Typeface.DEFAULT);
            chip.setBackground(sel?capTint(CAP_CHIP,20):capGlass(CAP_UNSEL,20));
            chip.setElevation(0);
        }
    }
    void applyRange(String r){
        Calendar now=Calendar.getInstance();int y=now.get(Calendar.YEAR),mo=now.get(Calendar.MONTH);
        SimpleDateFormat f=new SimpleDateFormat("yyyy-MM-dd",Locale.CHINA);
        if(r.equals("全部时间")){qStart=null;qEnd=null;}
        else if(r.equals("本月")){qStart=String.format(Locale.CHINA,"%04d-%02d-01",y,mo+1);qEnd=f.format(now.getTime());}
        else if(r.equals("上月")){Calendar c=(Calendar)now.clone();c.add(Calendar.MONTH,-1);
            qStart=String.format(Locale.CHINA,"%04d-%02d-01",c.get(Calendar.YEAR),c.get(Calendar.MONTH)+1);
            qEnd=String.format(Locale.CHINA,"%04d-%02d-%02d",c.get(Calendar.YEAR),c.get(Calendar.MONTH)+1,c.getActualMaximum(Calendar.DAY_OF_MONTH));
            }
        else if(r.equals("今年")){qStart=y+"-01-01";qEnd=f.format(now.getTime());}
        else if(r.equals("去年")){qStart=(y-1)+"-01-01";qEnd=(y-1)+"-12-31";}
        else{ // 自定义: start then end; only mark selected once both picked,
               // cancelling either picker leaves the previous range untouched
            showGlassDatePicker(y,mo,1,"选择开始日期",a->{
                final String start=String.format(Locale.CHINA,"%04d-%02d-%02d",a[0],a[1]+1,a[2]);
                showGlassDatePicker(y,mo,now.get(Calendar.DAY_OF_MONTH),"选择结束日期",b->{
                    String picked=String.format(Locale.CHINA,"%04d-%02d-%02d",b[0],b[1]+1,b[2]);
                    qStart=picked.compareTo(start)<0?picked:start;
                    qEnd=picked.compareTo(start)<0?start:picked;
                    qRange=r;paintRangeChips();
                    refreshQuery();
                });
            });
            return;
        }
        qRange=r;paintRangeChips();
        refreshQuery();
    }
    void refreshQuery(){
        if(qResultBox==null)return;
        StringBuilder where=new StringBuilder("ledger=?");ArrayList<String> args=new ArrayList<>();args.add(ledger());
        if(qType>=0){where.append(" AND type=?");args.add(""+qType);}
        if(!qCat.equals("全部")){
            if("微信".equals(qCat)){where.append(" AND category IN (?,?)");args.add("微信");args.add("微信收入");}
            else if("支付宝".equals(qCat)){where.append(" AND category IN (?,?)");args.add("支付宝");args.add("支付宝收入");}
            else if("红包".equals(qCat)){where.append(" AND category IN (?,?)");args.add("红包");args.add("转账红包");}
            else if("其他".equals(qCat)&&qType==1){where.append(" AND category IN (?,?)");args.add("其他");args.add("其他收入");}
            else{where.append(" AND category=?");args.add(qCat);}
        }
        if(!qAccount.equals("全部账户")){where.append(" AND account=?");args.add(qAccount);}
        if(qStart!=null){where.append(" AND date>=?");args.add(qStart);}
        if(qEnd!=null){where.append(" AND date<=?");args.add(qEnd);}
        if(!qText.isEmpty()){where.append(" AND (note LIKE ? OR category LIKE ? OR CAST(amount AS TEXT) LIKE ? OR account LIKE ?)");
            String like="%"+qText+"%";
            args.add(like);args.add(like);args.add(like);args.add(like);}
        String[] a=args.toArray(new String[0]);
        double exp=sum("SELECT COALESCE(SUM(amount),0) FROM records WHERE "+where+" AND type=0",a);
        double inc=sum("SELECT COALESCE(SUM(amount),0) FROM records WHERE "+where+" AND type=1",a);
        long n=count("SELECT COUNT(*) FROM records WHERE "+where,a);
        qSummary.setText("共 "+n+" 笔 · 支出 "+money(exp)+" · 收入 "+money(inc));
        qResultBox.removeAllViews();
        Cursor c=db.rawQuery("SELECT id,amount,category,note,date,type,time,account,tags FROM records WHERE "+where+" ORDER BY "+ORDER_MANUAL+" LIMIT 500",a);
        String lastDay="";boolean empty=true;
        while(c.moveToNext()){empty=false;
            long id=c.getLong(0);double amt=c.getDouble(1);String cat=c.getString(2),note=c.getString(3),date=c.getString(4);int type=c.getInt(5);String time=c.getString(6);
            if(!date.equals(lastDay)){lastDay=date;
                TextView dh=tv(date+" · "+dayLabel(date),13,SUB,true);dh.setPadding(dp(2),dp(16),0,dp(8));qResultBox.addView(dh);}
            // draggable=true: 查询 rows reorder by long-press drag with
            // the same squeeze physics as 明细/日历 (same-day only;
            // persistDayOrder merges safely under active filters).
            View r=recordRow(id,amt,cat,note,date,type,time,c.getString(7),c.getString(8),true,null);
            LinearLayout.LayoutParams rp=lp(-1,-2);rp.bottomMargin=dp(1);rp.leftMargin=dp(2);rp.rightMargin=dp(2);qResultBox.addView(r,rp); // v16.72 centred (2+2, was right-only 4)
        }
        c.close();
        if(empty){TextView e=tv("没有找到符合条件的记录",14,SUB,false);e.setGravity(Gravity.CENTER);e.setPadding(0,dp(28),0,0);qResultBox.addView(e);}
        if(n>500)qResultBox.addView(tv("仅显示最近500笔，缩小范围可看更早的",12,SUB,false));
    }

    // ---------- Add / Edit ----------
    void confirmDelete(final long id){
        showIosConfirm("删除这条记录？","删了就找不回来了哦","删除",true,
            ()->{db.delete("records","id=?",new String[]{""+id});exitJiggle();refreshAll();toast("已删除");});
    }
    double evalAmt(String expr){
        try{
            if(expr==null||expr.trim().isEmpty())return 0;
            String e=expr.replace(" ","");
            double total=0;int i=0;int sign=1;
            if(e.startsWith("-")){sign=-1;i=1;}else if(e.startsWith("+"))i=1;
            while(i<e.length()){
                int j=i;while(j<e.length()&&(Character.isDigit(e.charAt(j))||e.charAt(j)=='.'))j++;
                if(j==i)return 0;
                total+=sign*Double.parseDouble(e.substring(i,j));
                if(j>=e.length())break;
                char op=e.charAt(j);if(op!='+'&&op!='-')return 0;
                sign=op=='+'?1:-1;i=j+1;
                if(i>=e.length())return total; // trailing operator ignored
            }
            return total;
        }catch(Exception ex){return 0;}
    }
    void showAdd(final Object[] rec){showAdd(rec,null);}
    // onEditChanged (nullable): run after a save/delete dismiss, for
    // callers whose surface stays open underneath (分类详情流水).
    // Cancel/outside/back never runs it - nothing changed, and the
    // surface underneath is revealed as-is.
    void showAdd(final Object[] rec,final Runnable onEditChanged){
        final boolean editing=rec!=null;
        final int[] type={editing?(Integer)rec[5]:0};
        final String[] selCat={editing?normCat((String)rec[2]):CATS[0]};
        final Calendar cal=Calendar.getInstance();
        // Legacy records have no real time (DB default 00:00): show
        // 未记录 instead of a fake 00:00, and keep it unset on save
        // unless the user picks a time.
        final boolean[] timeSet={true};
        if(editing){try{String t=rec.length>6&&rec[6]!=null?(String)rec[6]:"00:00";
            if("00:00".equals(t))timeSet[0]=false;
            cal.setTime(new SimpleDateFormat("yyyy-MM-dd HH:mm",Locale.CHINA).parse((String)rec[4]+" "+t));}catch(Exception e){}}
        ScrollView sv=new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        sv.setOverScrollMode(View.OVER_SCROLL_NEVER);
        sv.setClipChildren(true);sv.setClipToPadding(true);
        // No invalidateGlass(sv) here: it recursively invalidated the
        // whole dialog tree on EVERY scroll event, forcing all ~17
        // glass circles to redraw per frame while the keyboard pan /
        // user scroll moved - a main 修改记录 jank source. The glass
        // light phase inside a dialog barely changes; skip it.
        LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.setPadding(dp(22),dp(22),dp(22),dp(8));
        // v17.27: enlarged segment capsule overflows into the box
        // padding; default clipChildren sliced it flat at the padding
        // edge (owner screenshot). ScrollView still clips at dialog bounds.
        box.setClipChildren(false);box.setClipToPadding(false);
        sv.addView(box);
        TextView rt=tv(editing?"修改记录":"记一笔",20,INK,true);rt.setPadding(0,0,0,dp(14));box.addView(rt);
        final Runnable[] paintRef=new Runnable[1];
        // v17.27 (owner: 记一笔支出/收入也做放大胶囊效果): same
        // dragGlass enlarged elastic capsule as bottom bar / query
        // segment. Wrapper bounds expanded with padding + negative
        // margins (like qTypeBox) so the enlarged pill overflowing
        // the segment box is not clipped flat by the dialog layout;
        // visual position unchanged.
        LinearLayout typeSegWrap=new LinearLayout(this);typeSegWrap.setOrientation(LinearLayout.VERTICAL);
        typeSegWrap.setPadding(dp(26),dp(26),dp(26),dp(26));
        typeSegWrap.setClipChildren(false);typeSegWrap.setClipToPadding(false);
        typeSegWrap.setTranslationZ(dp(12));
        typeSegWrap.addView(makeSegment(new String[]{"支出","收入"},type[0],
            new int[]{CAP_EXPENSE,CAP_INCOME},ti->{type[0]=ti; if(paintRef[0]!=null)paintRef[0].run();},true),lp(-1,-2));
        LinearLayout.LayoutParams tswp=lp(-1,-2);
        tswp.topMargin=-dp(26);tswp.bottomMargin=-dp(26);
        tswp.leftMargin=-dp(26);tswp.rightMargin=-dp(26);
        box.addView(typeSegWrap,tswp);
        final EditText amt=new EditText(this);amt.setHint("0.00");amt.setTextSize(38);amt.setTextColor(darkTheme()?Color.WHITE:INK);amt.setHintTextColor(darkTheme()?Color.WHITE:SUB);
        amt.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);
        amt.setGravity(Gravity.CENTER);amt.setBackground(null);amt.setPadding(0,dp(16),0,dp(4));
        if(editing)amt.setText(new DecimalFormat("0.00").format((Double)rec[1])); // 13.80 from frame one, no format jump
        box.addView(amt);
        // grid + account row switch as one unit, so the account chips and
        // everything below glide with the height change instead of snapping
        final LinearLayout switchWrap=new LinearLayout(this);switchWrap.setOrientation(LinearLayout.VERTICAL);
        box.addView(switchWrap,lp(-1,-2));
        // Section labels (owner): the circles on top are the category
        // （支出分类 / 收入分类）, the choice below is the account the
        // money comes from / lands in （支出所用账户 / 收入到账户）.
        final TextView catLabel=tv("支出分类",13,SUB,true);
        catLabel.setPadding(dp(6),dp(10),0,dp(8));
        switchWrap.addView(catLabel,lp(-1,-2));
        final LinearLayout grid=new LinearLayout(this);grid.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams gridLp=lp(-1,-2);gridLp.leftMargin=dp(4);gridLp.rightMargin=dp(4);switchWrap.addView(grid,gridLp);
        final ArrayList<Account> accList=loadAccounts();
        final String[] selAcc={editing&&rec.length>7&&rec[7]!=null?(String)rec[7]:accList.get(0).key};
        final TextView expAccLabel=tv("支出所用账户",13,SUB,true);
        expAccLabel.setPadding(dp(6),dp(2),0,dp(2));
        switchWrap.addView(expAccLabel,lp(-1,-2));
        HorizontalScrollView accHs=new HorizontalScrollView(this);accHs.setHorizontalScrollBarEnabled(false);
        accHs.setOverScrollMode(View.OVER_SCROLL_NEVER);accHs.setClipChildren(true);
        accHs.setFillViewport(true);
        final LinearLayout accBox=new LinearLayout(this);accBox.setPadding(0,dp(6),0,dp(2));
        accHs.addView(accBox);switchWrap.addView(accHs);
        // Income layout (owner): categories on top （生活费/工资/兼职/理财/
        // 红包/其他）, below them a separate "收入到账户" choice - 微信/支付宝/
        // 现金/银行卡/其他账户 as capsule chips in one row. 微信/支付宝 are
        // accounts the money lands in, not categories. 其他账户 can carry
        // his own remark (note hint prompts for it when selected).
        final LinearLayout incomeAccWrap=new LinearLayout(this);
        incomeAccWrap.setOrientation(LinearLayout.VERTICAL);
        TextView accLabel=tv("收入到账户 · 微信/支付宝转账红包可不选分类",13,SUB,true);
        accLabel.setPadding(dp(6),dp(2),0,dp(2));
        incomeAccWrap.addView(accLabel);
        // v16.53 (owner): income accounts use the same horizontal
        // capsule chips as 支出所用账户， not glass circles.
        HorizontalScrollView incomeAccHs=new HorizontalScrollView(this);
        incomeAccHs.setHorizontalScrollBarEnabled(false);
        incomeAccHs.setOverScrollMode(View.OVER_SCROLL_NEVER);
        incomeAccHs.setClipChildren(true);
        incomeAccHs.setFillViewport(true);
        final LinearLayout incomeAccRow=new LinearLayout(this);
        incomeAccRow.setOrientation(LinearLayout.HORIZONTAL);
        incomeAccRow.setPadding(0,dp(6),0,dp(2));
        incomeAccHs.addView(incomeAccRow);
        incomeAccWrap.addView(incomeAccHs);
        switchWrap.addView(incomeAccWrap,lp(-1,-2));
        final boolean[] accManual={editing};
        final EditText[] noteRef=new EditText[1];
        final Runnable[] paintAcc=new Runnable[1];
        paintAcc[0]=()->{
            boolean income=type[0]==1;
            catLabel.setText(income?"收入分类":"支出分类");
            expAccLabel.setVisibility(income?View.GONE:View.VISIBLE);
            accHs.setVisibility(income?View.GONE:View.VISIBLE);
            incomeAccWrap.setVisibility(income?View.VISIBLE:View.GONE);
            if(!income){
                accBox.removeAllViews();
                accBox.setGravity(Gravity.NO_GRAVITY);
                for(int i=0;i<accList.size();i++){
                    final Account acc=accList.get(i);
                    View chip=chipView(acc.icon,acc.name,acc.key.equals(selAcc[0]),CAP_ACCOUNT);
                    chip.setOnClickListener(v->{hapticTick();selAcc[0]=acc.key;accManual[0]=true;paintAcc[0].run();});
                    accBox.addView(chip);
                }
                return;
            }
            // The five income accounts, in the owner's order. Matched by
            // key/name/icon so renamed accounts still show up.
            String[] want={"微信","支付宝","现金","银行卡","其他账户"};
            ArrayList<Account> incAccs=new ArrayList<>();
            for(String w:want)for(Account a:accList){
                boolean m=w.equals(a.key)||w.equals(a.name)
                    ||("微信".equals(w)&&"__wechat__".equals(a.icon))
                    ||("支付宝".equals(w)&&"__alipay__".equals(a.icon));
                if(m&&!incAccs.contains(a)){incAccs.add(a);break;}
            }
            // 其他账户 must always be offered (owner): if he deleted it
            // from the asset page earlier, re-add it so income landing
            // there still shows in assets and query.
            boolean hasOther=false;
            for(Account a:incAccs)if("其他账户".equals(a.key))hasOther=true;
            if(!hasOther){
                Account other=new Account("其他账户","其他账户","__line_dots__",0);
                accList.add(other);saveAccounts(accList);incAccs.add(other);
            }
            if(incAccs.isEmpty())incAccs.addAll(accList);
            // Editing a record whose account is outside the five (e.g.
            // 校园卡）: keep that account selectable so saving never
            // silently moves the money to a different account.
            Account cur=null;for(Account a:accList)if(a.key.equals(selAcc[0]))cur=a;
            if(editing&&cur!=null&&!incAccs.contains(cur))incAccs.add(cur);
            boolean selOk=false;for(Account a:incAccs)if(a.key.equals(selAcc[0]))selOk=true;
            if(!selOk||!accManual[0]){
                // New income defaults to 微信 (where his income usually
                // lands) until he taps an account himself.
                Account def=null;
                for(Account a:incAccs)
                    if("__wechat__".equals(a.icon)||"微信".equals(a.key)||"微信".equals(a.name)){def=a;break;}
                if(def==null&&!incAccs.isEmpty())def=incAccs.get(0);
                if(def!=null&&(!selOk||!accManual[0]))selAcc[0]=def.key;
            }
            // 其他账户可以自行备注 (owner): prompt in the note field.
            // Combined with 其他 category so neither prompt is lost.
            if(noteRef[0]!=null){
                boolean otherAcc="其他账户".equals(selAcc[0]);
                boolean otherCat="其他".equals(selCat[0]);
                noteRef[0].setHint(otherAcc&&otherCat
                    ?"备注：自己写明是什么收入、到哪个账户"
                    :otherAcc?"备注：自己写明是哪个账户"
                    :otherCat?"备注：自己写明是什么收入"
                    :"红包".equals(selCat[0])?"备注：谁发的红包":"备注");
            }
            // Same capsule chips as 支出所用账户 (v16.53, owner).
            incomeAccRow.removeAllViews();
            incomeAccRow.setGravity(Gravity.NO_GRAVITY);
            for(Account acc:incAccs){
                View chip=chipView(acc.icon,acc.name,acc.key.equals(selAcc[0]),CAP_ACCOUNT);
                chip.setOnClickListener(v->{hapticTick();selAcc[0]=acc.key;accManual[0]=true;paintAcc[0].run();});
                incomeAccRow.addView(chip);
            }
        };
        final Runnable[] paint=new Runnable[1];
        paint[0]=()->{
            boolean exp=type[0]==0;
            grid.removeAllViews();
            ArrayList<String> catList=new ArrayList<>(Arrays.asList(exp?CATS:IN_CATS));
            ArrayList<String> iconList=new ArrayList<>(Arrays.asList(exp?ICONS:IN_ICONS));
            ArrayList<Integer> colList=new ArrayList<>();
            for(int c:(exp?COLORS:IN_COLORS))colList.add(c);
            // Editing a legacy record whose category was 微信/支付宝 (now
            // accounts, not categories): keep it as an extra selectable
            // circle so saving never silently rewrites its category.
            if(!exp&&editing&&("微信".equals(selCat[0])||"支付宝".equals(selCat[0]))){
                catList.add(selCat[0]);
                iconList.add(iconOf(selCat[0],1));
                colList.add(colorOf(selCat[0],1));
            }
            String[] cats=catList.toArray(new String[0]);
            String[] icons=iconList.toArray(new String[0]);
            int[] cols=new int[colList.size()];
            for(int i=0;i<cols.length;i++)cols[i]=colList.get(i);
            boolean found=false;for(String s:cats)if(s.equals(selCat[0]))found=true;
            // Income category is optional: a standalone 微信/支付宝
            // transfer or red packet needs no category (owner), so a
            // fresh income starts with none selected instead of forcing
            // 生活费. Expense always has a category.
            if(!found)selCat[0]=exp?cats[0]:"";
            LinearLayout row=null;
            for(int i=0;i<cats.length;i++){
                if(i%4==0){row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);
                    LinearLayout.LayoutParams rp=lp(-1,-2);rp.bottomMargin=dp(12);grid.addView(row,rp);}
                final String cat=cats[i];boolean sel=cat.equals(selCat[0]);
                // weighted slot (1/4 of dialog width) + fixed square circle centered inside:
                // always 4 per row, always a true standard circle, never stretched/overflowed
                FrameLayout slot=new FrameLayout(this);
                LinearLayout cell=new LinearLayout(this);cell.setOrientation(LinearLayout.VERTICAL);cell.setGravity(Gravity.CENTER);
                cell.setBackground(sel?capGlassOr(CAP_CATEGORY,cols[i],60).asSimple():capUnselCircle());
                cell.setPadding(0,dp(4),0,dp(4));
                View ic=iconView(icons[i],20);
                if(sel&&ic instanceof LineIconView)
                    ((LineIconView)ic).setLineColor(capTextColorFor(CAP_CATEGORY,cols[i]));
                LinearLayout.LayoutParams icLp=new LinearLayout.LayoutParams(dp(28),dp(28));
                icLp.gravity=Gravity.CENTER_HORIZONTAL;cell.addView(ic,icLp);
                TextView lb=tv(cat,11,sel?capTextColorFor(CAP_CATEGORY,cols[i]):capUnselText(),sel);lb.setGravity(Gravity.CENTER);
                lb.setSingleLine(true);cell.addView(lb);
                cell.setOnClickListener(v->{
                    hapticTick();
                    // Tapping the selected income category again clears
                    // it (back to no-category 转账红包 mode).
                    selCat[0]=(!exp&&cat.equals(selCat[0]))?"":cat;
                    // repaint selection in place - rebuilding the grid here
                    // destroyed the pressed cell and flashed the whole grid
                    int n=0;
                    for(int ri=0;ri<grid.getChildCount();ri++){
                        View rowV=grid.getChildAt(ri); if(!(rowV instanceof LinearLayout))continue;
                        LinearLayout rowL=(LinearLayout)rowV;
                        for(int si=0;si<rowL.getChildCount()&&n<cats.length;si++){
                            View slotV=rowL.getChildAt(si); if(!(slotV instanceof FrameLayout))continue;
                            FrameLayout slotF=(FrameLayout)slotV; if(slotF.getChildCount()==0)continue;
                            View cellV=slotF.getChildAt(0); boolean isSel=cats[n].equals(selCat[0]);
                            cellV.setBackground(isSel?capGlassOr(CAP_CATEGORY,cols[n],60).asSimple():capUnselCircle());
                            if(cellV instanceof LinearLayout&&((LinearLayout)cellV).getChildCount()>1){
                                View icV=((LinearLayout)cellV).getChildAt(0);
                                if(icV instanceof LineIconView)
                                    ((LineIconView)icV).setLineColor(isSel
                                        ?capTextColorFor(CAP_CATEGORY,cols[n])
                                        :lineColor(((LineIconView)icV).token));
                                View lbV=((LinearLayout)cellV).getChildAt(1);
                                if(lbV instanceof TextView)((TextView)lbV).setTextColor(isSel?capTextColorFor(CAP_CATEGORY,cols[n]):capUnselText());
                            }
                            n++;
                        }
                    }
                    if(noteRef[0]!=null)noteRef[0].setHint(
                        !exp&&"其他".equals(selCat[0])?"备注：自己写明是什么收入"
                        :!exp&&"红包".equals(selCat[0])?"备注：谁发的红包":"备注");
                    if(paintAcc[0]!=null)paintAcc[0].run();
                });
                pressAnim(cell);
                FrameLayout.LayoutParams cp=new FrameLayout.LayoutParams(dp(60),dp(60));
                cp.gravity=Gravity.CENTER;slot.addView(cell,cp);
                row.addView(slot,new LinearLayout.LayoutParams(0,dp(64),1));
            }
            // Pad last row so circles keep same size/positions. The
            // income account choice is its own row below the grid.
            if(row!=null)while(row.getChildCount()<4)
                row.addView(new View(this),new LinearLayout.LayoutParams(0,dp(64),1));
            if(noteRef[0]!=null)noteRef[0].setHint(
                !exp&&"其他".equals(selCat[0])?"备注：自己写明是什么收入"
                :!exp&&"红包".equals(selCat[0])?"备注：谁发的红包":"备注");
            if(paintAcc[0]!=null)paintAcc[0].run();
        };
        paintRef[0]=()->crossFadeContent(switchWrap,type[0]==1?1:-1,paint[0]);
        paint[0].run();
        final EditText note=new EditText(this);noteRef[0]=note;
        note.setHint(type[0]==1&&"其他".equals(selCat[0])?"备注：自己写明是什么收入"
            :type[0]==1&&"红包".equals(selCat[0])?"备注：谁发的红包":"备注");
        note.setTextSize(15);
        // Near-opaque pill glass (same fix as 回到今天/date/time below):
        // translucent glassSoft melted into the near-white dialog at the
        // bottom edge, so the pill looked cut off / 缺了一块 underneath.
        note.setBackground(capGlass(CAP_INPUT,60));
        if(capColorStored[CAP_INPUT]!=0){
            note.setTextColor(capTextColor(CAP_INPUT));
            note.setHintTextColor(scaleAlpha(capTextColor(CAP_INPUT),0.55f));}
        note.setElevation(0);note.setPadding(dp(14),dp(12),dp(14),dp(12));
        if(editing&&rec[3]!=null)note.setText((String)rec[3]);
        // Final hint (incl. 其他账户 remark prompt) from paintAcc, now
        // that the note field exists.
        if(type[0]==1&&paintAcc[0]!=null)paintAcc[0].run();
        LinearLayout.LayoutParams np=lp(-1,-2);np.topMargin=dp(12);box.addView(note,np);
        // date + time
        LinearLayout dtRow=new LinearLayout(this);
        // v16.97 简约线条日历/时钟图标 (owner: 去掉emoji)
        final LinearLayout dateBtn=new LinearLayout(this),timeBtn=new LinearLayout(this);
        final TextView dateTv=new TextView(this),timeTv=new TextView(this);
        String[] dtToks={"__line_calendar__","__line_clock__"};
        LinearLayout[] dtCaps={dateBtn,timeBtn}; TextView[] dtTvs={dateTv,timeTv};
        for(int i=0;i<2;i++){
            LinearLayout b=dtCaps[i];
            b.setOrientation(LinearLayout.HORIZONTAL);b.setGravity(Gravity.CENTER);
            b.setElevation(0);b.setPadding(dp(8),0,dp(8+capReserveR()),dp(capReserveB())); // v17.34
            b.setBackground(capGlass(CAP_INPUT,60));
            LineIconView ic=new LineIconView(dtToks[i]);
            b.addView(ic,new LinearLayout.LayoutParams(dp(20),dp(20)));
            TextView t=dtTvs[i];t.setTextSize(14);
            t.setTextColor(capColorStored[CAP_INPUT]!=0?capTextColor(CAP_INPUT):INK);
            t.setSingleLine(true);t.setIncludeFontPadding(false);t.setPadding(dp(6),0,0,0);
            b.addView(t,new LinearLayout.LayoutParams(-2,-2));
            pressAnim(b);}
        final Runnable dtPaint=()->{
            dateTv.setText(new SimpleDateFormat("yyyy年M月d日",Locale.CHINA).format(cal.getTime()));
            timeTv.setText(timeSet[0]?new SimpleDateFormat("HH:mm",Locale.CHINA).format(cal.getTime()):"未记录");
        };
        dtPaint.run();
        dateBtn.setOnClickListener(v->showGlassDatePicker(
            cal.get(Calendar.YEAR),cal.get(Calendar.MONTH),cal.get(Calendar.DAY_OF_MONTH),"选择日期",
            a->{cal.set(a[0],a[1],a[2]);dtPaint.run();}));
        timeBtn.setOnClickListener(v->showGlassTimePicker(
            cal.get(Calendar.HOUR_OF_DAY),cal.get(Calendar.MINUTE),
            a->{cal.set(Calendar.HOUR_OF_DAY,a[0]);cal.set(Calendar.MINUTE,a[1]);timeSet[0]=true;dtPaint.run();}));
        LinearLayout.LayoutParams d1=new LinearLayout.LayoutParams(0,dp(50),1.4f);d1.rightMargin=dp(8);
        dtRow.addView(dateBtn,d1);dtRow.addView(timeBtn,new LinearLayout.LayoutParams(0,dp(50),1));
        LinearLayout.LayoutParams dtp=lp(-1,-2);dtp.topMargin=dp(10);box.addView(dtRow,dtp);
        // Buttons in-card under the scroll area (fixed, not scrolling
        // away) instead of the stock button bar - see pillButton note.
        Button del=editing?pillButton("删除",2):null;
        Button cancel=pillButton("取消",0),save=pillButton("保存",1);
        LinearLayout outer=new LinearLayout(this);outer.setOrientation(LinearLayout.VERTICAL);
        outer.addView(sv,new LinearLayout.LayoutParams(-1,0,1f));
        LinearLayout row=editing?pillRow(del,cancel,save):pillRow(cancel,save);
        row.setPadding(dp(22),dp(10),dp(22),dp(16));
        outer.addView(row,lp(-1,-2));
        final GlassDialog dlg=new GlassDialog(this); dlg.setContentView(outer);
        cancel.setOnClickListener(v->dlg.dismiss());
        if(editing)del.setOnClickListener(v->showIosConfirm("删除这条记录？","删了就找不回来了哦","删除",true,()->{db.delete("records","id=?",new String[]{""+(Long)rec[0]});exitJiggle();dlg.dismissThen(()->{refreshAll();toast("已删除");if(onEditChanged!=null)onEditChanged.run();});}));
        save.setOnClickListener(v->{
                double val=evalAmt(amt.getText().toString().trim());if(val<=0){toast("先输入金额哦");return;}
                if(val<=0){toast("金额要大于0哦");return;}
                String saveCat=selCat[0];
                if(type[0]==1&&(saveCat==null||saveCat.isEmpty())){
                    boolean wxAli=false;
                    for(Account a:accList)if(a.key.equals(selAcc[0]))
                        wxAli="__wechat__".equals(a.icon)||"__alipay__".equals(a.icon)
                            ||"微信".equals(a.key)||"支付宝".equals(a.key)
                            ||"微信".equals(a.name)||"支付宝".equals(a.name);
                    if(wxAli)saveCat="转账红包";
                    else{toast("先选收入分类哦");return;}
                }
                ContentValues cv=new ContentValues();
                cv.put("amount",val);cv.put("category",saveCat);cv.put("note",note.getText().toString().trim());
                cv.put("date",new SimpleDateFormat("yyyy-MM-dd",Locale.CHINA).format(cal.getTime()));
                cv.put("time",timeSet[0]?new SimpleDateFormat("HH:mm",Locale.CHINA).format(cal.getTime()):"00:00");
                cv.put("type",type[0]);cv.put("account",selAcc[0]);
                cv.put("tags","");cv.put("ledger",ledger());
                String newDate=cv.getAsString("date");
                if(!editing||!newDate.equals(rec[4]))
                    cv.put("sort_order",-(int)(System.currentTimeMillis()/1000));
                if(editing)db.update("records",cv,"id=?",new String[]{""+rec[0]});
                else db.insert("records",null,cv);
                month.set(Calendar.YEAR,cal.get(Calendar.YEAR));month.set(Calendar.MONTH,cal.get(Calendar.MONTH));
                hapticConfirm();playSaveSound();dlg.dismissThen(()->{refreshAll();toast("记好啦");if(onEditChanged!=null)onEditChanged.run();});
        });
        // Bottom-anchored sheet, fixed height (v11.4): the keyboard
        // resize now only shrinks the ScrollView area - title, amount,
        // category grid and the 删除/取消/保存 row keep their places,
        // buttons stay right above the keyboard, nothing squeezes.
        // No hardware layer: a layer had to re-raster the whole
        // dialog on every resize frame; direct display-list redraw
        // of the simple-glass circles is far cheaper. STATE_HIDDEN
        // stops the IME auto-showing before the enter spring ends.
        dlg.fixedHeightDp=600;
        dlg.bottomAnchored=true;
        dlg.noHardwareLayer=true;
        dlg.hideKeyboardOnDismiss=true;
        prepDialog(dlg,400,0.5f);
        if(dlg.getWindow()!=null)
            dlg.getWindow().setSoftInputMode(
                // PAN, not RESIZE: the fixed-height sheet glides
                // up with the keyboard as one piece instead of
                // relayout/resize per IME frame (the jump).
                WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN
                |WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        dlg.setOnShowListener(d->{
            animateDialogIn(dlg);
            amt.postDelayed(()->{
                if(!dlg.isShowing()||dlg.dismissing)return;
                amt.requestFocus();
                android.view.inputmethod.InputMethodManager imm=
                    (android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                if(imm!=null)imm.showSoftInput(amt,android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
            },290);
        });
        dlg.show();
    }
}
