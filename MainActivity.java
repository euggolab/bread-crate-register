package com.breadcrateregister;

import android.app.*;
import android.os.Bundle;
import android.graphics.Typeface;
import android.content.*;
import android.database.Cursor;
import android.database.sqlite.*;
import android.view.*;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    DB db;
    LinearLayout root, rows;
    TextView dateLabel, totals;
    String selectedDate;
    final String[] initial = {"Powerstar","Benson","Mwololo","Seasons","Peter","Edwin","David","Samuel","Eric","Titus","Alex","Vincent","Bramuel","Duke"};
    final HashMap<Long, EditText[]> fields = new HashMap<>();
    final HashMap<Long, EditText> reasons = new HashMap<>();
    final SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        db = new DB(this);
        Calendar c = Calendar.getInstance(); c.add(Calendar.DAY_OF_YEAR, -1);
        selectedDate = fmt.format(c.getTime());
        build();
        loadDay();
    }

    int dp(float n) { return (int)(n * getResources().getDisplayMetrics().density); }
    TextView text(String s, int size, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        t.setTextColor(0xff17251e); t.setPadding(0,dp(5),0,dp(5)); return t;
    }
    void build() {
        ScrollView sc = new ScrollView(this);
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16),dp(14),dp(16),dp(24)); root.setBackgroundColor(0xfff5f8f6);
        sc.addView(root); setContentView(sc);

        TextView title = text("BREAD CRATE REGISTER",22,true);
        title.setTextColor(0xff145c3d); root.addView(title);
        TextView subtitle = text("Offline daily crate movements",13,false);
        subtitle.setTextColor(0xff607067); root.addView(subtitle);

        Button dateBtn = new Button(this); dateBtn.setText("Select date: " + selectedDate);
        dateBtn.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            try { c.setTime(fmt.parse(selectedDate)); } catch(Exception ignored) {}
            new DatePickerDialog(this,(view,y,m,d)->{
                Calendar x = Calendar.getInstance(); x.set(y,m,d);
                selectedDate = fmt.format(x.getTime()); loadDay();
            },c.get(Calendar.YEAR),c.get(Calendar.MONTH),c.get(Calendar.DAY_OF_MONTH)).show();
        });
        root.addView(dateBtn);

        TextView dash = text("COMBINED DASHBOARD",17,true); dash.setPadding(0,dp(14),0,dp(4)); root.addView(dash);
        totals = text("",15,true); totals.setBackgroundColor(0xffe4f1e9); totals.setPadding(dp(12),dp(12),dp(12),dp(12)); root.addView(totals);

        TextView shopTitle = text("SHOP ACCOUNTS",17,true); shopTitle.setPadding(0,dp(18),0,dp(5)); root.addView(shopTitle);
        TextView hint = text("Enter each shop's opening balance, deliveries, collections and any adjustment. Closing balances calculate automatically.",12,false);
        hint.setTextColor(0xff607067); root.addView(hint);

        LinearLayout header = new LinearLayout(this); header.setOrientation(LinearLayout.HORIZONTAL);
        String[] hs = {"Shop","Opening","Delivered","Collected","Adjust","Closing"};
        int[] weights = {2,1,1,1,1,1};
        for(int i=0;i<hs.length;i++){ TextView h=text(hs[i],10,true); h.setTextColor(0xff145c3d); h.setGravity(Gravity.CENTER); header.addView(h,new LinearLayout.LayoutParams(0,-2,weights[i])); }
        root.addView(header);
        rows = new LinearLayout(this); rows.setOrientation(LinearLayout.VERTICAL); root.addView(rows);

        Button add = new Button(this); add.setText("+ Add another shop"); add.setOnClickListener(v->addShopDialog()); root.addView(add);
        Button save = new Button(this); save.setText("SAVE DAILY RECORD"); save.setTextColor(-1); save.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff197a50));
        save.setOnClickListener(v->saveDay()); root.addView(save);
        TextView note = text("Records are stored on this phone. Use Android backup or export a backup before changing or resetting your phone.",11,false);
        note.setTextColor(0xff607067); note.setPadding(0,dp(12),0,0); root.addView(note);
    }

    void addShopDialog() {
        EditText e = new EditText(this); e.setHint("Shop name");
        new AlertDialog.Builder(this).setTitle("Add shop").setView(e)
            .setPositiveButton("Add",(d,w)->{
                String n=e.getText().toString().trim();
                if(!n.isEmpty()){ db.addShop(n); loadDay(); }
            }).setNegativeButton("Cancel",null).show();
    }

    void loadDay() {
        dateLabel = null;
        if(rows==null) return;
        rows.removeAllViews(); fields.clear(); reasons.clear();
        Cursor shops = db.getReadableDatabase().rawQuery("SELECT id,name FROM shops ORDER BY id",null);
        while(shops.moveToNext()) {
            long id=shops.getLong(0); String name=shops.getString(1);
            int[] vals = db.getOrCreate(selectedDate,id);
            LinearLayout line = new LinearLayout(this); line.setOrientation(LinearLayout.HORIZONTAL);
            line.setPadding(0,dp(5),0,dp(5));
            TextView nm=text(name,12,true); nm.setGravity(Gravity.CENTER_VERTICAL);
            line.addView(nm,new LinearLayout.LayoutParams(0,dp(52),2));
            EditText[] es = new EditText[4];
            for(int j=0;j<4;j++){
                EditText e=new EditText(this); e.setText(String.valueOf(vals[j]));
                e.setInputType(2); e.setTextSize(12); e.setSingleLine(true); e.setSelectAllOnFocus(true);
                e.setGravity(Gravity.CENTER); e.setPadding(0,0,0,0);
                line.addView(e,new LinearLayout.LayoutParams(0,dp(52),1)); es[j]=e;
            }
            TextView close=text(String.valueOf(vals[0]+vals[1]-vals[2]+vals[3]),12,true);
            close.setGravity(Gravity.CENTER); line.addView(close,new LinearLayout.LayoutParams(0,dp(52),1));
            fields.put(id,es);
            rows.addView(line);
            EditText reason=new EditText(this); reason.setSingleLine(true); reason.setTextSize(11);
            reason.setHint("Adjustment reason for "+name+" (optional)");
            reasons.put(id,reason); rows.addView(reason);
            View div=new View(this); div.setBackgroundColor(0xffdce6df); rows.addView(div,new LinearLayout.LayoutParams(-1,dp(1)));
            for(EditText e:es) e.setOnFocusChangeListener((v,has)->{ if(!has) updateTotalsPreview(); });
        }
        shops.close();
        updateTotalsPreview();
        setTitle("Bread Crate Register");
    }

    int val(EditText e) { try { return Integer.parseInt(e.getText().toString().trim()); } catch(Exception ex){ return 0; } }
    void updateTotalsPreview() {
        int o=0,d=0,c=0,a=0,cl=0;
        for(EditText[] es:fields.values()){
            int x=val(es[0]), y=val(es[1]), z=val(es[2]), q=val(es[3]);
            o+=x; d+=y; c+=z; a+=q; cl+=x+y-z+q;
        }
        totals.setText("Opening: "+o+"     Delivered: "+d+"\nCollected: "+c+"     Adjustments: "+a+"\nCLOSING BALANCE: "+cl);
    }
    void saveDay() {
        SQLiteDatabase w=db.getWritableDatabase();
        w.beginTransaction();
        try {
            for(Long id:fields.keySet()){
                EditText[] es=fields.get(id);
                ContentValues cv=new ContentValues();
                cv.put("day",selectedDate); cv.put("shop_id",id);
                cv.put("opening",val(es[0])); cv.put("delivered",val(es[1]));
                cv.put("collected",val(es[2])); cv.put("adjustment",val(es[3]));
                cv.put("reason",reasons.get(id).getText().toString());
                w.insertWithOnConflict("entries",null,cv,SQLiteDatabase.CONFLICT_REPLACE);
            }
            w.setTransactionSuccessful();
            Toast.makeText(this,"Daily crate record saved",Toast.LENGTH_SHORT).show();
        } finally { w.endTransaction(); }
        updateTotalsPreview();
    }

    class DB extends SQLiteOpenHelper {
        DB(Context c){super(c,"bread_crates.db",null,1);}
        public void onCreate(SQLiteDatabase d){
            d.execSQL("CREATE TABLE shops(id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT UNIQUE)");
            d.execSQL("CREATE TABLE entries(day TEXT,shop_id INTEGER,opening INTEGER,delivered INTEGER,collected INTEGER,adjustment INTEGER,reason TEXT,PRIMARY KEY(day,shop_id))");
            for(String s:initial){ ContentValues v=new ContentValues(); v.put("name",s); d.insert("shops",null,v); }
        }
        public void onUpgrade(SQLiteDatabase d,int o,int n){}
        void addShop(String n){ ContentValues v=new ContentValues(); v.put("name",n); getWritableDatabase().insertWithOnConflict("shops",null,v,SQLiteDatabase.CONFLICT_IGNORE); }
        int[] getOrCreate(String day,long shop){
            Cursor c=getReadableDatabase().rawQuery("SELECT opening,delivered,collected,adjustment FROM entries WHERE day=? AND shop_id=?",new String[]{day,String.valueOf(shop)});
            if(c.moveToFirst()){int[] a={c.getInt(0),c.getInt(1),c.getInt(2),c.getInt(3)}; c.close(); return a;} c.close();
            int opening=0;
            Cursor prev=getReadableDatabase().rawQuery("SELECT day FROM entries WHERE shop_id=? AND day<? ORDER BY day DESC LIMIT 1",new String[]{String.valueOf(shop),day});
            if(prev.moveToFirst()){
                String pd=prev.getString(0); prev.close();
                Cursor p=getReadableDatabase().rawQuery("SELECT opening+delivered-collected+adjustment FROM entries WHERE day=? AND shop_id=?",new String[]{pd,String.valueOf(shop)});
                if(p.moveToFirst()) opening=p.getInt(0); p.close();
            } else prev.close();
            return new int[]{opening,0,0,0};
        }
    }
}
