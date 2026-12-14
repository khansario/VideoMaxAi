package com.videomax.ai

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds
import android.webkit.URLUtil

class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  MobileAds.initialize(this) {}
  setContent { VideoMaxApp() }
 }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VideoMaxApp() {
 val context=LocalContext.current
 var url by remember { mutableStateOf("") }
 var status by remember { mutableStateOf("Ready") }
 var selectedUri by remember { mutableStateOf<Uri?>(null) }
 var count by remember { mutableIntStateOf(0) }

 val picker=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
  if(uri!=null) {
   try { context.contentResolver.takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_:Exception) {}
   selectedUri=uri; status="Local media selected"
  }
 }
 val player=remember(selectedUri) {
  selectedUri?.let { u -> ExoPlayer.Builder(context).build().apply { setMediaItem(MediaItem.fromUri(u)); prepare() } }
 }
 DisposableEffect(player) { onDispose { player?.release() } }

 MaterialTheme(colorScheme=darkColorScheme(primary=androidx.compose.ui.graphics.Color(0xFFFF5555),surface=androidx.compose.ui.graphics.Color(0xFF151D30))) {
  Scaffold(topBar={ TopAppBar(title={ Column { Text("VIDEOMAX AI",fontWeight=FontWeight.Bold); Text("Authorized media downloader",style=MaterialTheme.typography.labelSmall) } },navigationIcon={ Icon(Icons.Default.SmartDisplay,null,Modifier.padding(start=16.dp),tint=MaterialTheme.colorScheme.primary) },colors=TopAppBarDefaults.topAppBarColors(containerColor=MaterialTheme.colorScheme.surface)) },
   bottomBar={ AdMobBanner() }) { padding ->
   Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(18.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
    Text("Your media workspace",style=MaterialTheme.typography.headlineSmall,fontWeight=FontWeight.Bold)
    Text("Download direct media files only when you have permission and the source permits it. YouTube links open in YouTube.")
    OutlinedTextField(value=url,onValueChange={url=it},modifier=Modifier.fillMaxWidth(),label={Text("Paste a video URL")},placeholder={Text("https://example.com/video.mp4")},leadingIcon={Icon(Icons.Default.Link,null)},singleLine=true)
    Button(onClick={
     val uri=parseHttpUri(url)
     if(uri==null) toast(context,"Enter a valid http or https URL")
     else if(isYouTube(uri.host.orEmpty())) { openYouTube(context,uri); status="Opened YouTube. Offline copies remain in the official app." }
     else {
      val filename=URLUtil.guessFileName(uri.toString(),null,null).ifBlank{"videomax_${System.currentTimeMillis()}.mp4"}
      try {
       val req=DownloadManager.Request(uri).setTitle(filename).setDescription("VideoMax AI authorized download").setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED).setAllowedOverMetered(true).setAllowedOverRoaming(false).setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS,filename)
       (context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).enqueue(req)
       count++; status="Download queued: $filename"; toast(context,"Download added to Android Downloads")
      } catch(e:Exception) { status="Download failed: ${e.message ?: "unknown error"}" }
     }
    },modifier=Modifier.fillMaxWidth()) { Icon(Icons.Default.Download,null); Spacer(Modifier.width(8.dp)); Text("Analyze / Download") }
    OutlinedButton(onClick={picker.launch(arrayOf("video/*","audio/*"))},modifier=Modifier.fillMaxWidth()) { Icon(Icons.Default.FolderOpen,null); Spacer(Modifier.width(8.dp)); Text("Import local media") }
    Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) { Text("Activity",fontWeight=FontWeight.SemiBold); Text(status,color=MaterialTheme.colorScheme.primary); Text("Downloads started: $count"); Text("Direct media URLs only. This app does not extract or decrypt YouTube streams.",style=MaterialTheme.typography.bodySmall) } }
    if(selectedUri!=null && player!=null) {
     Text("Media preview",fontWeight=FontWeight.SemiBold)
     AndroidView(factory={ctx->PlayerView(ctx).apply{this.player=player}},modifier=Modifier.fillMaxWidth().height(220.dp))
     Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) { Button(onClick={player.play()}){Text("Play")}; OutlinedButton(onClick={player.pause()}){Text("Pause")} }
    }
    HorizontalDivider()
    Text("Included features",fontWeight=FontWeight.SemiBold)
    Feature(Icons.Default.HighQuality,"Original source quality","Saves the file returned by the authorized direct URL.")
    Feature(Icons.Default.Download,"Background downloads","Android Download Manager and completion notification.")
    Feature(Icons.Default.VideoLibrary,"Local media player","Import and play files using Media3.")
    Feature(Icons.Default.MonetizationOn,"AdMob banner","Google test ad unit is configured; replace it before launch.")
    Text("Version 1.0.0",style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
   }
  }
 }
}

@Composable private fun AdMobBanner() {
 AndroidView(modifier=Modifier.fillMaxWidth().wrapContentHeight(),factory={ctx->AdView(ctx).apply{setAdSize(AdSize.BANNER);adUnitId=com.videomax.ai.BuildConfig.ADMOB_BANNER_ID;loadAd(AdRequest.Builder().build())}})
}
@Composable private fun Feature(icon:androidx.compose.ui.graphics.vector.ImageVector,title:String,desc:String) {
 Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) { Icon(icon,null,tint=MaterialTheme.colorScheme.primary); Column { Text(title,fontWeight=FontWeight.Medium); Text(desc,style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant) } }
}
private fun parseHttpUri(raw:String):Uri? = try { val u=Uri.parse(raw.trim()); if((u.scheme=="https"||u.scheme=="http")&&!u.host.isNullOrBlank()) u else null } catch(_:Exception){null}
private fun isYouTube(host:String):Boolean { val h=host.lowercase(); return h=="youtube.com"||h.endsWith(".youtube.com")||h=="youtu.be"||h.endsWith(".youtu.be") }
private fun openYouTube(c:Context,u:Uri) { val i=Intent(Intent.ACTION_VIEW,u).setPackage("com.google.android.youtube"); try{c.startActivity(i)}catch(_:Exception){c.startActivity(Intent(Intent.ACTION_VIEW,u))} }
private fun toast(c:Context,s:String){Toast.makeText(c,s,Toast.LENGTH_LONG).show()}
