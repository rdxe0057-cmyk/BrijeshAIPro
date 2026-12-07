package com.brijesh.aipro;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private final int BG = Color.rgb(8,13,24), PANEL = Color.rgb(17,27,45), BLUE = Color.rgb(56,189,248), WHITE = Color.WHITE, MUTED = Color.rgb(160,178,202);
    private android.content.SharedPreferences prefs;
    private Spinner provider;
    private EditText keyInput, promptInput;
    private TextView output, status;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("aipro_settings", MODE_PRIVATE);
        buildUi();
    }
    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(radius); return d;
    }
    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD); return t;
    }
    private void buildUi() {
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true); scroll.setBackgroundColor(BG);
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(22,26,22,28); scroll.addView(root);
        TextView brand = text("BRIJESH AI PRO", 25, WHITE, true); root.addView(brand);
        TextView sub = text("Your all-in-one AI workspace", 14, MUTED, false); LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1,-2); sp.topMargin=5; root.addView(sub,sp);
        LinearLayout chips = new LinearLayout(this); chips.setOrientation(LinearLayout.HORIZONTAL); chips.setPadding(0,18,0,18);
        for (String s : new String[]{"ChatGPT","Claude","Gemini"}) { TextView c=text(s,12,BLUE,true); c.setPadding(12,8,12,8); c.setBackground(shape(PANEL,30)); LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2); cp.rightMargin=8; chips.addView(c,cp); }
        root.addView(chips);
        root.addView(section("AI PROVIDER"));
        provider = new Spinner(this); String[] names={"ChatGPT (OpenAI)","Claude (Anthropic)","Gemini (Google)"}; provider.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, names));
        provider.setPadding(12,8,12,8); provider.setBackground(shape(PANEL,18)); root.addView(provider, params( -1,52,0,8));
        root.addView(section("API KEY"));
        keyInput = new EditText(this); keyInput.setSingleLine(true); keyInput.setTextColor(WHITE); keyInput.setHintTextColor(MUTED); keyInput.setHint("Paste your provider API key"); keyInput.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD); keyInput.setPadding(16,10,16,10); keyInput.setBackground(shape(PANEL,16)); root.addView(keyInput,params(-1,54,0,8));
        Button save = button("SAVE API KEY"); root.addView(save,params(-1,48,0,4));
        status=text("API key is stored on this device only.",12,MUTED,false); root.addView(status,params(-1,-2,0,8));
        root.addView(section("ASK ANYTHING"));
        promptInput=new EditText(this); promptInput.setTextColor(WHITE); promptInput.setHintTextColor(MUTED); promptInput.setHint("Type your message here..."); promptInput.setGravity(Gravity.TOP|Gravity.START); promptInput.setMinLines(4); promptInput.setPadding(16,14,16,14); promptInput.setBackground(shape(PANEL,16)); root.addView(promptInput,params(-1,-2,0,10));
        Button send=button("SEND MESSAGE  ➜"); root.addView(send,params(-1,52,0,12));
        root.addView(section("AI RESPONSE"));
        output=text("Your AI response will appear here.",15,WHITE,false); output.setPadding(16,16,16,16); output.setMinHeight(130); output.setGravity(Gravity.TOP|Gravity.START); output.setBackground(shape(PANEL,16)); root.addView(output,params(-1,-2,0,10));
        TextView foot=text("Brijesh AI Pro • Add your own API key to start",11,MUTED,false); foot.setGravity(Gravity.CENTER); root.addView(foot,params(-1,-2,0,18));
        save.setOnClickListener(v->{String k=keyInput.getText().toString().trim(); if(k.isEmpty()){status.setText("Please enter an API key first.");return;} prefs.edit().putString(keyName(),k).apply(); status.setText("Saved for "+providerName()+" on this device.");});
        provider.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onNothingSelected(AdapterView<?> a){} public void onItemSelected(AdapterView<?> a,View v,int p,long id){keyInput.setText(prefs.getString(keyName(),"")); status.setText("API key settings for "+providerName()+".");}});
        send.setOnClickListener(v->sendPrompt());
        setContentView(scroll);
        keyInput.setText(prefs.getString(keyName(),""));
    }
    private LinearLayout.LayoutParams params(int w,int h,int top,int bottom){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(w,h);p.topMargin=top;p.bottomMargin=bottom;return p;}
    private TextView section(String s){TextView t=text(s,12,BLUE,true); LinearLayout.LayoutParams p=params(-1,-2,16,8); t.setLayoutParams(p);return t;}
    private Button button(String s){Button b=new Button(this);b.setText(s);b.setTextColor(Color.rgb(4,16,30));b.setTextSize(13);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);b.setAllCaps(false);b.setBackground(shape(BLUE,16));return b;}
    private String providerName(){return new String[]{"ChatGPT","Claude","Gemini"}[provider.getSelectedItemPosition()];}
    private String keyName(){return "key_"+provider.getSelectedItemPosition();}
    private void sendPrompt(){
        final String prompt=promptInput.getText().toString().trim(); final String key=prefs.getString(keyName(),""); final int which=provider.getSelectedItemPosition();
        if(prompt.isEmpty()){output.setText("Please type a message first.");return;} if(key.isEmpty()){output.setText("Please save your API key for "+providerName()+" first.");return;}
        output.setText("Thinking... please wait.");
        executor.execute(()->{try{String answer=which==0?askOpenAI(key,prompt):(which==1?askClaude(key,prompt):askGemini(key,prompt));runOnUiThread(()->output.setText(answer));}catch(Exception e){runOnUiThread(()->output.setText("Request failed: "+e.getMessage()+"\n\nCheck your API key, internet connection and provider billing/limits."));}});
    }
    private String post(String endpoint,String auth,String body,boolean anthropic)throws Exception{
        HttpURLConnection c=(HttpURLConnection)new URL(endpoint).openConnection(); c.setRequestMethod("POST");c.setConnectTimeout(20000);c.setReadTimeout(60000);c.setDoOutput(true);c.setRequestProperty("Content-Type","application/json");
        if(anthropic){c.setRequestProperty("x-api-key",auth);c.setRequestProperty("anthropic-version","2023-06-01");}else if(auth!=null)c.setRequestProperty("Authorization","Bearer "+auth);
        try(OutputStream os=c.getOutputStream()){os.write(body.getBytes(StandardCharsets.UTF_8));}
        int code=c.getResponseCode();InputStream is=(code>=200&&code<300)?c.getInputStream():c.getErrorStream();ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] buf=new byte[4096];int n;while((n=is.read(buf))!=-1)out.write(buf,0,n);String response=out.toString("UTF-8");if(code<200||code>=300)throw new Exception("HTTP "+code+": "+response);return response;
    }
    private String askOpenAI(String key,String prompt)throws Exception{
        JSONObject root=new JSONObject();root.put("model","gpt-4o-mini");JSONArray msgs=new JSONArray();JSONObject m=new JSONObject();m.put("role","user");m.put("content",prompt);msgs.put(m);root.put("messages",msgs);
        JSONObject r=new JSONObject(post("https://api.openai.com/v1/chat/completions",key,root.toString(),false));return r.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content");
    }
    private String askClaude(String key,String prompt)throws Exception{
        JSONObject root=new JSONObject();root.put("model","claude-3-5-haiku-latest");root.put("max_tokens",1200);JSONArray msgs=new JSONArray();JSONObject m=new JSONObject();m.put("role","user");m.put("content",prompt);msgs.put(m);root.put("messages",msgs);
        JSONObject r=new JSONObject(post("https://api.anthropic.com/v1/messages",key,root.toString(),true));return r.getJSONArray("content").getJSONObject(0).getString("text");
    }
    private String askGemini(String key,String prompt)throws Exception{
        JSONObject part=new JSONObject();part.put("text",prompt);JSONArray parts=new JSONArray();parts.put(part);JSONObject content=new JSONObject();content.put("parts",parts);JSONArray contents=new JSONArray();contents.put(content);JSONObject root=new JSONObject();root.put("contents",contents);
        String url="https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key="+java.net.URLEncoder.encode(key,"UTF-8");
        JSONObject r=new JSONObject(post(url,null,root.toString(),false));return r.getJSONArray("candidates").getJSONObject(0).getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text");
    }
    @Override protected void onDestroy(){super.onDestroy();executor.shutdown();}
}
