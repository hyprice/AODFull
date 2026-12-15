package com.hyprice.aodfull;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.BitmapDrawable;
import android.text.format.DateFormat;
import android.view.*;
import android.widget.*;
import java.io.File;
import java.util.Calendar;
import de.robv.android.xposed.*;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class Main implements IXposedHookLoadPackage {
    static final String PKG = "com.transsion.aod";
    static final String DIR = "/data/data/" + PKG + "/files/";
    static final String TAG = "hyprice_aodfull";

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lp) {
        // Hanya proses AOD asli, supaya layar pengaturan tidak ikut berubah
        if (!PKG.equals(lp.packageName) || !lp.processName.contains("dreams")) return;
        XposedHelpers.findAndHookMethod(LayoutInflater.class, "inflate",
                int.class, ViewGroup.class, boolean.class, new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam p) {
                try {
                    final Context c = ((LayoutInflater) p.thisObject).getContext();
                    String name = c.getResources().getResourceEntryName((Integer) p.args[0]);
                    if (!name.startsWith("gallery_custom_style")) return;
                    final View v = (View) p.getResult();
                    v.post(new Runnable() {
                        public void run() { apply(c, v); }
                    });
                } catch (Throwable t) { XposedBridge.log(t); }
            }
        });
    }

    static View find(Context c, View v, String id) {
        return v.findViewById(c.getResources().getIdentifier(id, "id", PKG));
    }

    static void apply(Context c, View v) {
        try {
            View content = find(c, v, "content_root");
            View photo = find(c, v, "custom_image");
            if (content == null || !(photo instanceof ImageView)
                    || !(v.getRootView() instanceof ViewGroup)) return;
            ViewGroup root = (ViewGroup) v.getRootView();
            View old = root.findViewWithTag(TAG);
            if (old != null) root.removeView(old);

            FrameLayout full = new FrameLayout(c);
            full.setTag(TAG);
            full.setBackgroundColor(Color.BLACK);

            ImageView img = new ImageView(c);
            img.setScaleType(ImageView.ScaleType.CENTER_CROP);
            Bitmap bmp = BitmapFactory.decodeFile(DIR + "aodfull.jpg");
            Bitmap shown = bmp;
            if (bmp != null) {
                img.setImageBitmap(bmp);
            } else {
                // cadangan: foto yang dipilih di menu Photo Frame
                Drawable d = ((ImageView) photo).getDrawable();
                if (d != null && d.getConstantState() != null) d = d.getConstantState().newDrawable();
                img.setImageDrawable(d);
                if (d instanceof BitmapDrawable)
                    shown = ((BitmapDrawable) d).getBitmap().copy(Bitmap.Config.ARGB_8888, false);
            }
            full.addView(img, new FrameLayout.LayoutParams(-1, -1));
            full.addView(new Clock(c, shown), new FrameLayout.LayoutParams(-1, -1));
            content.setAlpha(0f);
            root.addView(full, new ViewGroup.LayoutParams(-1, -1));
        } catch (Throwable t) { XposedBridge.log(t); }
    }

    static class Clock extends View {
        // Garis tengah tiap angka (kotak 216x474), diukur dari jam lock screen
        static final String[][] G = {
            {"M108,34 C149,34 182,72 182,150 L182,324 C182,402 149,440 108,440 C67,440 34,402 34,324 L34,150 C34,72 67,34 108,34 Z"},
            {"M132,36 L132,440", "M132,36 C112,82 84,104 46,118"},
            {"M40,132 C40,70 68,34 108,34 C150,34 180,70 180,130 C180,180 158,218 128,262 L38,440 L182,440"},
            {"M44,98 C52,55 76,34 110,34 C150,34 176,68 176,125 C176,190 142,228 92,228", "M92,228 C150,228 182,268 182,333 C182,400 150,440 108,440 C68,440 44,415 36,374"},
            {"M90,36 C82,135 62,235 34,331 L188,331", "M156,174 L156,440"},
            {"M170,34 L54,34 L44,236 C60,205 84,192 112,192 C155,192 182,236 182,312 C182,396 150,440 106,440 C70,440 46,418 36,382"},
            null,
            {"M34,34 L182,34 C148,160 106,300 92,440"},
            {"M108,34 C146,34 170,62 170,112 L170,150 C170,198 146,228 108,228 C70,228 46,198 46,150 L46,112 C46,62 70,34 108,34 Z",
             "M108,228 C153,228 182,258 182,312 L182,356 C182,410 153,440 108,440 C63,440 34,410 34,356 L34,312 C34,258 63,228 108,228 Z"},
            {"M108,34 C149,34 182,72 182,150 L182,175 C182,235 149,272 108,272 C67,272 34,235 34,175 L34,150 C34,72 67,34 108,34 Z",
             "M182,150 L182,330 C182,402 150,440 108,440 C64,440 36,408 36,348"}
        };

        final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        final Bitmap photo;
        Bitmap blur;
        int tint = 0xFFD8F5EA;

        Clock(Context c, Bitmap photo) {
            super(c);
            this.photo = photo;
            try {
                if (photo == null) return;
                Bitmap s = photo;
                for (int i = 0; i < 4; i++)
                    s = Bitmap.createScaledBitmap(s, Math.max(1, s.getWidth() / 2), Math.max(1, s.getHeight() / 2), true);
                blur = Bitmap.createScaledBitmap(s, s.getWidth() * 4, s.getHeight() * 4, true);
                int a = Bitmap.createScaledBitmap(s, 1, 1, true).getPixel(0, 0);
                tint = Color.rgb((Color.red(a) * 3 + 255 * 7) / 10, (Color.green(a) * 3 + 255 * 7) / 10,
                        (Color.blue(a) * 3 + 255 * 7) / 10);
            } catch (Throwable t) { XposedBridge.log(t); }
        }

        static Path parse(String d) {
            Path path = new Path();
            String[] t = d.replaceAll("([MLCZ])", " $1 ").trim().split("[ ,]+");
            int i = 0;
            while (i < t.length) {
                char k = t[i++].charAt(0);
                if (k == 'Z') { path.close(); continue; }
                float[] n = new float[k == 'C' ? 6 : 2];
                for (int j = 0; j < n.length; j++) n[j] = Float.parseFloat(t[i++]);
                if (k == 'M') path.moveTo(n[0], n[1]);
                else if (k == 'L') path.lineTo(n[0], n[1]);
                else path.cubicTo(n[0], n[1], n[2], n[3], n[4], n[5]);
            }
            return path;
        }

        static Path glyph(int digit) {
            Paint s = new Paint(Paint.ANTI_ALIAS_FLAG);
            s.setStyle(Paint.Style.STROKE);
            s.setStrokeWidth(68);
            s.setStrokeCap(Paint.Cap.ROUND);
            s.setStrokeJoin(Paint.Join.ROUND);
            Path all = new Path();
            for (String d : G[digit == 6 ? 9 : digit]) {
                Path outline = new Path();
                s.getFillPath(parse(d), outline);
                if (!all.op(outline, Path.Op.UNION)) all.addPath(outline);
            }
            if (digit == 6) { // 6 = angka 9 diputar 180 derajat
                Matrix m = new Matrix();
                m.setRotate(180, 108, 237);
                all.transform(m);
            }
            return all;
        }

        @Override
        protected void onDraw(Canvas cv) {
            float w = getWidth(), h = getHeight(), u = w / 1177f;
            Calendar now = Calendar.getInstance();
            boolean h24 = DateFormat.is24HourFormat(getContext());

            p.setShader(null);
            p.setStyle(Paint.Style.FILL);
            p.setColor(tint);
            p.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            p.setTextAlign(Paint.Align.CENTER);
            p.setTextSize(64 * u);
            cv.drawText(DateFormat.format("EEE, MMM d", now).toString(), w / 2, h * 280 / 2576, p);

            digits(cv, DateFormat.format(h24 ? "HH" : "hh", now).toString(), h * 323 / 2576, w, u);
            digits(cv, DateFormat.format("mm", now).toString(), h * 841 / 2576, w, u);
            postInvalidateDelayed(1000);
        }

        void digits(Canvas cv, String s, float top, float w, float u) {
            int a = s.charAt(0) - '0', b = s.charAt(1) - '0';
            float wa = (a == 4 ? 222 : 216) * 1.2f * u, wb = (b == 4 ? 222 : 216) * 1.2f * u, gap = 30 * u;
            float x = (w - wa - wb - gap) / 2;
            glass(cv, a, x, top, u);
            glass(cv, b, x + wa + gap, top, u);
        }

        void glass(Canvas cv, int digit, float x, float y, float u) {
            Path path = glyph(digit);
            Matrix m = new Matrix();
            m.setScale(1.2f * u, u);
            m.postTranslate(x, y);
            path.transform(m);

            p.setStyle(Paint.Style.FILL);
            if (blur != null) {
                // foto yang diburamkan, diposisikan sama seperti CENTER_CROP
                float sc = Math.max((float) getWidth() / blur.getWidth(), (float) getHeight() / blur.getHeight());
                Matrix bm = new Matrix();
                bm.setScale(sc, sc);
                bm.postTranslate((getWidth() - blur.getWidth() * sc) / 2, (getHeight() - blur.getHeight() * sc) / 2);
                BitmapShader sh = new BitmapShader(blur, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
                sh.setLocalMatrix(bm);
                p.setShader(sh);
                p.setColor(Color.BLACK);
                cv.drawPath(path, p);
                p.setShader(null);
            }
            p.setColor(0x55FFFFFF);
            cv.drawPath(path, p);

            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(3 * u);
            p.setShader(new LinearGradient(0, y, 0, y + 474 * u,
                    new int[]{0x99FFFFFF, 0x30FFFFFF, 0xB0FFFFFF}, null, Shader.TileMode.CLAMP));
            p.setColor(Color.BLACK);
            cv.drawPath(path, p);
            p.setShader(null);
        }
    }
}
