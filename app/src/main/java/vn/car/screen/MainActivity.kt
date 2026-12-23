package vn.car.screen

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.WindowManager
import android.widget.*

class MainActivity : Activity(), LocationListener {
  private lateinit var speed: TextView
  private val lm by lazy { getSystemService(LOCATION_SERVICE) as LocationManager }

  override fun onCreate(state: Bundle?) {
    super.onCreate(state)
    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    val clock = TextClock(this).apply {
      format24Hour = "HH:mm"; format12Hour = "HH:mm"
      textSize = 48f; setTextColor(Color.WHITE); gravity = Gravity.CENTER
    }
    speed = TextView(this).apply { text = "–"; textSize = 100f; setTextColor(Color.WHITE); gravity = Gravity.CENTER }
    val unit = TextView(this).apply { text = "km/h"; textSize = 20f; setTextColor(Color.LTGRAY); gravity = Gravity.CENTER }
    val left = column().apply { gravity = Gravity.CENTER; addView(clock); addView(speed); addView(unit) }

    val grid = column()
    grid.addView(row(
      button("Bản đồ", "#0B63C4") { open(Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q="))) },
      button("Nhạc", "#8A3FFC") { open(Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MUSIC)) }
    ), weight())
    grid.addView(row(
      button("Gọi điện", "#12753F") { open(Intent(Intent.ACTION_DIAL)) },
      button("Zalo", "#A14A00") {
        val zalo = packageManager.getLaunchIntentForPackage("com.zing.zalo")
        if (zalo != null) open(zalo) else toast("Chưa cài Zalo")
      }
    ), weight())

    val root = LinearLayout(this).apply { setBackgroundColor(Color.parseColor("#07111F")) }
    root.addView(left, LinearLayout.LayoutParams(0, -1, 1f))
    root.addView(grid, LinearLayout.LayoutParams(0, -1, 1.3f))
    setContentView(root)
    if (!granted()) requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION), 1)
  }

  private fun column() = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
  private fun weight() = LinearLayout.LayoutParams(-1, 0, 1f)
  private fun row(vararg views: Button) = LinearLayout(this).apply {
    views.forEach { addView(it, LinearLayout.LayoutParams(0, -1, 1f).apply { setMargins(12, 12, 12, 12) }) }
  }
  private fun button(label: String, color: String, action: () -> Unit) = Button(this).apply {
    text = label; textSize = 28f; isAllCaps = false
    setTextColor(Color.WHITE); setBackgroundColor(Color.parseColor(color))
    setOnClickListener { action() }
  }
  private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()
  private fun open(i: Intent) {
    try { startActivity(i) } catch (e: Exception) { toast("Không tìm thấy ứng dụng phù hợp") }
  }
  private fun granted() = checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED

  override fun onResume() {
    super.onResume()
    if (granted() && lm.allProviders.contains(LocationManager.GPS_PROVIDER))
      lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000L, 0f, this)
  }
  override fun onPause() { super.onPause(); lm.removeUpdates(this) }
  override fun onLocationChanged(l: Location) { speed.text = if (l.hasSpeed()) Math.round(l.speed * 3.6f).toString() else "–" }
  override fun onProviderEnabled(provider: String) {}
  override fun onProviderDisabled(provider: String) { speed.text = "–" }
  @Deprecated("Deprecated in Java")
  override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
}
