package ai.tilak.maya

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.concurrent.Executors

class MainActivity : Activity(), TextToSpeech.OnInitListener {
 private lateinit var tts:TextToSpeech
 private lateinit var status:TextView
 private lateinit var input:EditText
 private lateinit var chat:TextView
 private var ttsReady=false
 private var groqKey=""
 private val worker=Executors.newSingleThreadExecutor()
 private val features=listOf("Hindi voice conversation","Single microphone","Hindi text to speech","Groq AI chat (API key required)","YouTube open and song search","Instagram open","Instagram Reels open","Facebook open","Facebook video open","WhatsApp open","Chrome and Google search","Google Maps","Camera","Android settings","Weather shortcut","Date and time","Study search","Journal","Mood check-in","Voice command history","App shortcuts","Accessibility settings","Privacy guidance","Share links","Video ideas","Scripts","Captions","Hashtags","Translation","Writing help","Math help","General knowledge","Social action confirmation","100-feature roadmap")
 private val lavender=Color.rgb(150,173,255)

 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);window.statusBarColor=Color.rgb(7,12,40);window.navigationBarColor=Color.rgb(7,12,40);tts=TextToSpeech(this,this);buildHome()}
 override fun onInit(result:Int){ttsReady=result==TextToSpeech.SUCCESS;if(ttsReady)tts.language=Locale("hi","IN")}
 private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
 private fun rounded(c:Int,r:Float=20f)=GradientDrawable().apply{setColor(c);cornerRadius=r}
 private fun txt(s:String,z:Float,c:Int=Color.WHITE,b:Boolean=false)=TextView(this).apply{text=s;textSize=z;setTextColor(c);if(b)setTypeface(null,Typeface.BOLD)}

 private fun buildHome(){
  val root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(15,9,15,10);background=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(0xFF070D2B.toInt(),0xFF17275F.toInt(),0xFF090F35.toInt()))}
  val top=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL}
  top.addView(txt("MAYA AI",22f,Color.WHITE,true),LinearLayout.LayoutParams(0,-2,1f))
  top.addView(txt("✦",25f,lavender,true))
  top.addView(txt("  ⚙  ",23f).apply{setOnClickListener{settingsDialog()}})
  root.addView(top)
  val scroll=ScrollView(this)
  val body=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;gravity=Gravity.CENTER_HORIZONTAL}
  body.addView(txt("Good evening,",15f,0xFFD1D8F2.toInt()))
  body.addView(txt("Tilak",28f,Color.WHITE,true))
  status=txt("माया तैयार है…",14f,lavender);body.addView(status)
  val avatarFrame=FrameLayout(this).apply{background=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(0xFF263D89.toInt(),0xFF111D53.toInt())).apply{cornerRadius=26f;setStroke(3,0xFF719BFF.toInt()};}}
  avatarFrame.addView(txt("👩🏻‍🎤",112f).apply{gravity=Gravity.CENTER;setOnClickListener{speak("नमस्ते! मैं माया हूँ। बताइए क्या करना है?")}},FrameLayout.LayoutParams(-1,-1))
  avatarFrame.addView(txt("✦ MAYA AI",12f).apply{setPadding(12,7,12,7);background=rounded(0xAA334C9B.toInt(),28f)},FrameLayout.LayoutParams(-2,-2,Gravity.TOP or Gravity.END).apply{setMargins(0,9,9,0)})
  body.addView(avatarFrame,LinearLayout.LayoutParams(-1,dp(270)).apply{setMargins(0,12,0,12)})
  val shortcuts=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
  shortcuts.addView(tile("♫  Gaane"){openUrl("https://www.youtube.com/results?search_query=Hindi+songs")})
  shortcuts.addView(tile("▣  Padhai"){openUrl("https://www.google.com/search?q=study+help")})
  shortcuts.addView(tile("✎  Journal"){journalDialog()})
  body.addView(shortcuts)
  val cards=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
  cards.addView(infoCard("☀ Mausam","Weather","मौसम खोजें"){openUrl("https://www.google.com/search?q=weather+near+me")})
  cards.addView(infoCard("▢ Aaj",java.text.SimpleDateFormat("dd",Locale.getDefault()).format(java.util.Date()),java.text.SimpleDateFormat("EEE, dd MMM",Locale.getDefault()).format(java.util.Date())){speak("आज "+java.text.SimpleDateFormat("EEEE, dd MMMM",Locale("hi","IN")).format(java.util.Date())+" है।")})
  cards.addView(infoCard("♥ Mood","कैसा है?","अपना मूड चुनें"){moodDialog()})
  body.addView(cards)
  chat=txt("माया से कुछ भी पूछो…",13f,0xFFD1D8F2.toInt());chat.setPadding(8,8,8,8);body.addView(chat)
  val composer=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL}
  input=EditText(this).apply{hint="माया से कुछ भी पूछो…";setHintTextColor(0xFF9AA8D5.toInt());setTextColor(Color.WHITE);textSize=14f;maxLines=2;background=rounded(0xFF202D68.toInt(),22f);setPadding(13,7,13,7)}
  composer.addView(input,LinearLayout.LayoutParams(0,dp(50),1f))
  composer.addView(txt("➤",24f).apply{gravity=Gravity.CENTER;background=rounded(0xFF536DD5.toInt(),50f);setOnClickListener{handle(input.text.toString())}},LinearLayout.LayoutParams(dp(50),dp(50)).apply{setMargins(7,0,0,0)})
  body.addView(composer)
  body.addView(txt("🎙",29f).apply{gravity=Gravity.CENTER;background=rounded(0xFF4268D8.toInt(),60f);contentDescription="माया से बोलें";setOnClickListener{listen()}},LinearLayout.LayoutParams(dp(66),dp(66)).apply{setMargins(0,10,0,5)})
  body.addView(txt("एक ही माइक्रोफोन • हिंदी Voice Assistant",11f,0xFFB8C5F4.toInt()))
  scroll.addView(body);root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
  val nav=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER;background=rounded(0xFF151F55.toInt(),18f);setPadding(4,8,4,8)}
  listOf("⌂\nHome","◎\nScan","▣\nVideo","♡\nYaadein","☰\nChat").forEachIndexed{i,s->
   nav.addView(txt(s,11f,if(i==0)lavender else Color.WHITE,i==0).apply{gravity=Gravity.CENTER;setOnClickListener{when(i){1->openUrl("https://lens.google.com/");2->openUrl("https://www.youtube.com/");3->journalDialog();4->featuresDialog()}}},LinearLayout.LayoutParams(0,-2,1f))
  }
  root.addView(nav);setContentView(root)
 }
 private fun tile(s:String,action:()->Unit)=txt(s,13f,Color.WHITE,true).apply{gravity=Gravity.CENTER;background=rounded(0xFF293A83.toInt(),17f);setPadding(5,12,5,12);setOnClickListener{action()};layoutParams=LinearLayout.LayoutParams(0,dp(47),1f).apply{setMargins(3,4,3,8)}}
 private fun infoCard(t:String,v:String,sub:String,action:()->Unit):LinearLayout{
  val c=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;background=rounded(0xFF202F70.toInt(),17f);setPadding(8,9,6,8);setOnClickListener{action()}}
  c.addView(txt(t,11f,0xFFB8C8FF.toInt()));c.addView(txt(v,17f,Color.WHITE,true));c.addView(txt(sub,10f,0xFFD1D8F2.toInt()))
  c.layoutParams=LinearLayout.LayoutParams(0,dp(100),1f).apply{setMargins(3,3,3,8)};return c
 }
 private fun listen(){
  if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO),41);return}
  try{startActivityForResult(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply{putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);putExtra(RecognizerIntent.EXTRA_LANGUAGE,"hi-IN");putExtra(RecognizerIntent.EXTRA_PROMPT,"माया को कमांड बोलिए")},42)}catch(_:Exception){speak("आवाज़ पहचान सेवा उपलब्ध नहीं है।")}
 }
 @Deprecated("Speech result callback")
 override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?){super.onActivityResult(requestCode,resultCode,data);if(requestCode==42&&resultCode==RESULT_OK){val q=data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty();input.setText(q);handle(q)}}
 private fun handle(raw:String){
  val q=raw.lowercase(Locale.ROOT).trim();if(q.isBlank())return
  chat.text="आप: "+raw
  when{
   q.contains("youtube")||q.contains("यूट्यूब")||q.contains("गाना")->openUrl(if(q.contains("खोलो")&&!q.contains("गाना"))"https://www.youtube.com/" else "https://www.youtube.com/results?search_query="+Uri.encode(raw))
   q.contains("instagram")||q.contains("इंस्टाग्राम")->openApp("com.instagram.android","https://www.instagram.com/")
   q.contains("facebook")||q.contains("फेसबुक")->openApp("com.facebook.katana","https://www.facebook.com/")
   q.contains("whatsapp")||q.contains("व्हाट्सएप")->openApp("com.whatsapp","https://www.whatsapp.com/")
   q.contains("chrome")||q.contains("क्रोम")->openApp("com.android.chrome","https://www.google.com/")
   q.contains("maps")||q.contains("मैप")->openUrl("https://maps.google.com/")
   q.contains("camera")||q.contains("कैमरा")->launch(Intent("android.media.action.IMAGE_CAPTURE"))
   q.contains("settings")||q.contains("सेटिंग")->launch(Intent(android.provider.Settings.ACTION_SETTINGS))
   q.contains("मदद")||q.contains("help")->featuresDialog()
   else->askGroq(raw)
  }
 }
 private fun askGroq(prompt:String){
  if(groqKey.isBlank()){status.text="Groq API Key सेटिंग में जोड़ें";speak("AI जवाब के लिए सेटिंग में Groq API Key डालिए।");return}
  status.text="माया सोच रही है…"
  worker.execute{
   try{
    val c=URL("https://api.groq.com/openai/v1/chat/completions").openConnection() as HttpURLConnection
    c.requestMethod="POST";c.connectTimeout=20000;c.readTimeout=30000;c.setRequestProperty("Authorization","Bearer "+groqKey);c.setRequestProperty("Content-Type","application/json");c.doOutput=true
    val messages=JSONArray().put(JSONObject().put("role","system").put("content","तुम माया नाम की मददगार हिंदी पर्सनल असिस्टेंट हो। स्वाभाविक और संक्षिप्त हिंदी में जवाब दो। फोन पर कार्रवाई करने का झूठा दावा मत करो।")).put(JSONObject().put("role","user").put("content",prompt))
    val payload=JSONObject().put("model","llama-3.3-70b-versatile").put("messages",messages).toString()
    c.outputStream.use{it.write(payload.toByteArray(Charsets.UTF_8))}
    val code=c.responseCode;val stream=if(code in 200..299)c.inputStream else c.errorStream
    val response=stream.bufferedReader().use{it.readText()};if(code !in 200..299)throw Exception("Groq HTTP "+code)
    val answer=JSONObject(response).getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content")
    runOnUiThread{chat.text="माया: "+answer;speak(answer)};c.disconnect()
   }catch(_:Exception){runOnUiThread{status.text="AI कनेक्शन उपलब्ध नहीं";speak("Groq से जवाब नहीं मिला। API Key और इंटरनेट जाँचिए।")}}
  }
 }
 private fun settingsDialog(){
  val field=EditText(this).apply{hint="gsk_… Groq API Key";setText(groqKey);inputType=android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD}
  AlertDialog.Builder(this).setTitle("Maya AI Settings").setMessage("Groq API Key केवल ऐप की चालू मेमोरी में रहेगी; ऐप बंद होने पर दोबारा डालनी होगी।").setView(field).setPositiveButton("सेव"){_,_->groqKey=field.text.toString().trim();speak(if(groqKey.isBlank())"Groq Key हटाई गई।" else "Groq AI तैयार है।")}.setNegativeButton("रद्द",null).show()
 }
 private fun journalDialog(){val f=EditText(this).apply{hint="आज की बात लिखें…"};AlertDialog.Builder(this).setTitle("माया Journal").setView(f).setPositiveButton("बोलकर सुनाओ"){_,_->speak(f.text.toString().ifBlank{"आज का दिन अच्छा बनाइए।"})}.setNegativeButton("बंद",null).show()}
 private fun moodDialog(){val m=arrayOf("😊 खुश","🙂 अच्छा","😐 सामान्य","😔 उदास","😴 थका हुआ");AlertDialog.Builder(this).setTitle("आज आपका मूड कैसा है?").setItems(m){_,i->speak("आपका मूड "+m[i]+" है। मैं आपके साथ हूँ।")}.show()}
 private fun featuresDialog(){val s=features.mapIndexed{i,v->(i+1).toString()+". "+v}.joinToString("\n");val box=ScrollView(this).apply{addView(txt(s,15f,Color.DKGRAY).apply{setPadding(20,18,20,18)})};AlertDialog.Builder(this).setTitle("Maya AI — फीचर सूची").setView(box).setPositiveButton("ठीक",null).show()}
 private fun openApp(pkg:String,fallback:String){val i=packageManager.getLaunchIntentForPackage(pkg);if(i!=null)launch(i)else openUrl(fallback)}
 private fun openUrl(url:String)=launch(Intent(Intent.ACTION_VIEW,Uri.parse(url)))
 private fun launch(i:Intent){try{startActivity(i);speak("जी, खोल रही हूँ।")}catch(_:Exception){speak("यह ऐप या सुविधा उपलब्ध नहीं है।")}}
 private fun speak(s:String){status.text=s.take(100);if(ttsReady)tts.speak(s,TextToSpeech.QUEUE_FLUSH,null,"maya-response")}
 override fun onDestroy(){worker.shutdownNow();if(::tts.isInitialized){tts.stop();tts.shutdown()};super.onDestroy()}
}
