package com.example.aquamind;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.view.View;

import androidx.core.graphics.PathParser;

import java.util.HashMap;
import java.util.Map;

/** Resolution-independent illustrations and line icons used across the four screens. */
final class Artwork extends View {
    enum Symbol {
        SEA, SMALL, GLASS, MUG, BOTTLE, DROP, CHART, BOOK, GEAR, BELL, CLOCK,
        PLUS, BACK, NEXT, CHECK, TARGET, EDIT, SUN, MOON, DEVICE, HEART, LEAF, WAVE, CALENDAR
    }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Map<String, Path> paths = new HashMap<>();
    private final Path bounds = new Path();
    private final Symbol symbol;
    private final int color;
    private Canvas surface;

    public Artwork(Context context) {
        this(context, Symbol.DROP, 0xff105fd9);
    }

    Artwork(Context context, Symbol symbol, int color) {
        super(context);
        this.symbol = symbol;
        this.color = color;
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
    }

    private void ink(int tint) {
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(tint);
    }

    private void gradient(float top, float bottom, int from, int to) {
        ink(0xffffffff);
        paint.setShader(new LinearGradient(0, top, 0, bottom, from, to, Shader.TileMode.CLAMP));
    }

    private void path(String data) {
        surface.drawPath(paths.computeIfAbsent(data, PathParser::createPathFromPathData), paint);
    }

    private void fill(int tint, String data) {
        ink(tint);
        path(data);
    }

    private void line(int tint, float width, String data) {
        ink(tint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(width);
        path(data);
    }

    private void circle(int tint, float x, float y, float r) {
        ink(tint);
        surface.drawCircle(x, y, r, paint);
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        surface = canvas;
        canvas.save();
        if (symbol == Symbol.SEA) {
            canvas.clipPath(bounds);
            canvas.scale(getWidth()/340f, getHeight()/230f);
            coast();
        } else if (symbol == Symbol.SMALL || symbol == Symbol.GLASS ||
                symbol == Symbol.MUG || symbol == Symbol.BOTTLE) {
            canvas.scale(getWidth()/48f, getHeight()/48f);
            vessel();
        } else {
            canvas.scale(getWidth()/24f, getHeight()/24f);
            icon();
        }
        canvas.restore();
        surface = null;
    }

    @Override protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        float radius = 26 * getResources().getDisplayMetrics().density;
        bounds.reset();
        bounds.addRoundRect(0,0,width,height,radius,radius,Path.Direction.CW);
    }

    private void daylight() {
        gradient(0, 166, 0xffb8e6ff, 0xffecfbff);
        surface.drawRect(0, 0, 340, 230, paint);
        circle(0x44ffffff, 271, 89, 53);
        circle(0x66ffffff, 271, 89, 42);
        circle(0xffffd285, 271, 89, 31);
        fill(0xbaffffff,"M286 80q3 -8 10 -7q6 -13 19 -5q11 -4 15 6q7 0 10 6Z M183 71q3 -7 10 -6q7 -11 16 -3q8 -3 13 4q9 0 10 5Z");
        line(0xff457aa1,1.6f,"M217 44q5 -1 8 4q1 -5 7 -7 M235 32q4 0 6 3q2 -4 5 -4 M201 51q4 0 6 3q1 -4 5 -4");
    }

    private void moonlight() {
        gradient(0,165,0xff101d3e,0xff274776);
        surface.drawRect(0,0,340,230,paint);
        circle(0x0fafdfff,277,72,51);
        circle(0x19afdfff,277,72,39);
        fill(0xffffedbb,"M279 45 C250 45 240 85 269 97 C285 103 300 94 305 81 C278 91 264 60 279 45Z");
        fill(0xffd3f3ff,"M207 34l1.5 5 4.5 1.5 -4.5 1.5 -1.5 5 -1.5 -5 -4.5 -1.5 4.5 -1.5Z M312 23l1 3 3 1 -3 1 -1 3 -1 -3 -3 -1 3 -1Z M167 92l1 4 4 1 -4 1 -1 4 -1 -4 -4 -1 4 -1Z");
        circle(0xff91caff,162,22,1.2f);
        circle(0xffffe6b7,232,69,1.6f);
        circle(0xff91caff,245,20,1.2f);
        circle(0xffd3f3ff,198,113,1.2f);
        circle(0xffd3f3ff,319,71,1.3f);
        circle(0xff91caff,185,63,1);
        circle(0xffffe6b7,289,55,1.5f);
    }

    private void coast() {
        boolean night = Ui.isDark(getContext());
        if (night) moonlight();
        else daylight();
        fill(night ? 0xff375c88 : 0xff9ed6ee,"M140 158Q193 119 231 130C270 143 296 86 340 92V177H140Z");
        fill(night ? 0xff1b365c : 0xff67b8de,"M192 167C234 131 270 150 295 122Q318 100 340 108V184H192Z");
        fill(night ? 0xff218aaf : 0xff55d6eb,"M0 149C60 133 98 163 156 151S273 132 340 146V230H0Z");
        fill(night ? 0xff17649b : 0xff28b8ed,"M0 158C61 142 106 186 177 158S274 165 340 141V230H0Z");
        // Sailboat
        line(night ? 0xffadcbe9 : 0xff204b77,2,"M257 91V156");
        fill(0xffffffff,"M253 94Q239 117 214 143L253 139Z");
        fill(0xffff8758,"M261 101Q280 121 288 142L261 138Z");
        fill(0xffffad71,"M261 103L274 140L261 138Z");
        fill(0xffff815d,"M256 91L240 85L256 82Z");
        fill(0xff24507c,"M209 149H293L281 162H222Z");
        line(0xffffffff,3,"M210 149H293");
        if (night) gradient(151,230,0xff13538c,0xff092552);
        else gradient(151,230,0xff128df1,0xff0950cc);
        path("M0 155C79 131 133 202 218 166S313 174 340 151V230H0Z");
        fill(0x441242bb,"M0 179Q48 150 141 181T340 171V230H0Z");
        line(0x99ffffff,1.5f,"M194 162h12 M261 171h13 M280 166h4 M84 171h10 M113 179h5 M35 161h5 M312 178h12");
        circle(0x77ffffff,159,162,2);
        circle(0x99ffffff,306,161,2);
    }

    private void vessel() {
        ink(0x18105baf);
        surface.drawOval(6,41,42,46,paint);
        String outline;
        String water;
        String shine;
        switch (symbol) {
            case BOTTLE -> {
                fill(0xff1558c5,"M18 2H30V9H18Z");
                line(0xff80bfff,1,"M21 3v4 M24 3v4 M27 3v4");
                outline = "M18 9H30V12Q36 16 36 21V39Q36 44 31 44H17Q12 44 12 39V21Q12 16 18 12Z";
                water = "M14 21Q19 18 24 20T34 20V39Q34 42 30 42H18Q14 42 14 39Z";
                shine = "M18 23V36";
            }
            case MUG -> {
                line(0xff70b6ee,4,"M33 17H38C47 17 44 34 34 34H32");
                outline = "M6 11H35V35Q35 43 27 43H14Q6 43 6 35Z";
                water = "M8 20Q14 17 21 20T33 19V35Q33 41 27 41H14Q8 41 8 35Z";
                shine = "M12 22V34";
            }
            default -> {
                if (symbol == Symbol.SMALL) {
                    outline = "M8 18H40L36 41Q36 43 33 43H15Q12 43 12 41Z";
                    water = "M11 26Q17 23 24 26T37 25L34 41H14Z";
                    shine = "M15 28L17 37";
                } else {
                    outline = "M9 7H39L35 41Q35 43 32 43H16Q13 43 13 41Z";
                    water = "M12 18Q18 15 24 18T36 17L33 41H15Z";
                    shine = "M16 21L18 36";
                }
            }
        }
        fill(0xffe6f8ff,outline);
        line(0xff6baee9,1.6f,outline);
        gradient(17,42,0xff54e8ff,0xff2678ee);
        path(water);
        line(0x99ffffff,2.5f,shine);
        if (symbol == Symbol.BOTTLE) {
            fill(0xffbbf5ff,"M13 26H35V36H13Z");
            fill(0xff1783e3,"M24 27Q18 33 24 35Q30 33 24 27Z");
        }
    }

    private void icon() {
        String drop = "M12 2C9 6 4 11 4 15A8 8 0 0 0 20 15C20 11 15 6 12 2Z";
        String data = switch (symbol) {
            case DROP -> drop + " M8 15Q8 18 11 19";
            case CHART -> "M4 20V12Q4 11 5 11H7V20Z M11 20V4H14V20Z M18 20V8H21V20Z";
            case BOOK -> "M12 6Q7 3 2 5V19Q7 17 12 20Q17 17 22 19V5Q17 3 12 6V20";
            case GEAR -> "M9 5L10 2H14L15 5L18 5L21 9L19 12L21 15L18 19L15 19L14 22H10L9 19H6L3 15L5 12L3 9L6 5Z M9 12A3 3 0 1 0 15 12A3 3 0 1 0 9 12";
            case BELL -> "M5 10A7 7 0 0 1 19 10Q19 15 21 17H3Q5 15 5 10Z M10 20Q12 23 14 20 M12 2V3";
            case CLOCK -> "M12 3A9 9 0 1 0 12 21A9 9 0 1 0 12 3 M12 7V12L15 14";
            case PLUS -> "M12 4V20M4 12H20";
            case NEXT -> "M9 6L15 12L9 18";
            case BACK -> "M15 6L9 12L15 18";
            case CHECK -> "M4 12L10 18L20 6";
            case TARGET -> "M19 11A8 8 0 1 1 13 5 M14 13A3 3 0 1 1 11 10 M11 13L20 4M17 3V7H21";
            case EDIT -> "M4 16L17 3L21 7L8 20L3 21Z M14 6L18 10";
            case SUN -> "M7 12A5 5 0 1 0 17 12A5 5 0 1 0 7 12 M12 2V4M12 20V22M2 12H4M20 12H22M5 5L6 6M18 18L19 19M5 19L6 18M18 6L19 5";
            case DEVICE -> "M8 2H16Q19 2 19 5V19Q19 22 16 22H8Q5 22 5 19V5Q5 2 8 2Z M10 18H14";
            case MOON -> "M10 3A9 9 0 1 0 21 14A9 9 0 0 1 10 3Z";
            case HEART -> "M12 21L4 13C-2 6 7 0 12 7C17 0 26 6 20 13Z";
            case LEAF -> "M6 18C-2 4 15 7 21 3Q21 24 6 18L3 22M6 18L15 11";
            case WAVE -> "M2 7Q5 4 12 7T22 7 M2 12Q5 9 12 12T22 12 M2 17Q5 14 12 17T22 17";
            case CALENDAR -> "M4 5H20V21H4Z M4 10H20 M8 3V7M16 3V7M8 14H10M14 14H16";
            default -> "";
        };
        line(color,1.85f,data);
    }
}
