package com.dan.proxy
import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import java.net.*
class MainActivity : Activity() {
 private lateinit var host: EditText
 private lateinit var port: EditText
 private lateinit var type: Spinner
 private lateinit var output: TextView
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  val root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(28,36,28,24); setBackgroundColor(Color.rgb(20,24,49)) }
  fun label(s:String,n:Float=16f)=TextView(this).apply { text=s; textSize=n; setTextColor(Color.WHITE) }
  root.addView(label("DAN PROXY",28f)); root.addView(label("PROXY MANAGER • IP CHECKER",12f))
  root.addView(label("Tipe proxy"))
  type=Spinner(this); type.adapter=ArrayAdapter(this,android.R.layout.simple_spinner_dropdown_item,listOf("HTTP","SOCKS")); root.addView(type)
  host=EditText(this).apply { hint="Alamat host proxy"; setSingleLine(); setTextColor(-1); setHintTextColor(-3355444) }; root.addView(host)
  port=EditText(this).apply { hint="Port"; inputType=2; setSingleLine(); setTextColor(-1); setHintTextColor(-3355444) }; root.addView(port)
  root.addView(Button(this).apply { text="CEK IP MELALUI PROXY"; setOnClickListener { checkIp(true) } })
  root.addView(Button(this).apply { text="CEK IP KONEKSI LANGSUNG"; setOnClickListener { checkIp(false) } })
  output=label("Status: belum diperiksa").apply { setPadding(0,24,0,0) }; root.addView(output)
  root.addView(Space(this),LinearLayout.LayoutParams(1,0,1f))
  root.addView(label("Gunakan proxy milik sendiri atau yang kamu punya izin.",12f))
  root.addView(label("BY DAN MARKET",12f).apply { gravity=Gravity.CENTER; setPadding(0,18,0,0) })
  setContentView(root)
 }
 private fun checkIp(useProxy:Boolean) {
  val h=host.text.toString().trim(); val p=port.text.toString().trim().toIntOrNull()
  if(useProxy && (h.isEmpty() || p==null || p !in 1..65535)) { output.text="Isi host dan port yang valid."; return }
  output.text="Memeriksa koneksi..."
  Thread {
   val result=try {
    val u=URL("https://api.ipify.org")
    val c=if(useProxy) u.openConnection(Proxy(if(type.selectedItemPosition==0) Proxy.Type.HTTP else Proxy.Type.SOCKS,InetSocketAddress(h,p!!))) else u.openConnection()
    c.connectTimeout=8000; c.readTimeout=8000; c.getInputStream().bufferedReader().use { it.readText() }
   } catch(e:Exception) { "Gagal: "+(e.message ?: "koneksi tidak tersedia") }
   runOnUiThread { output.text=if(result.startsWith("Gagal:")) result else "IP publik: $result" }
  }.start()
 }
}
