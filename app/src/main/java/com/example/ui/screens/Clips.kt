package com.example.ui.screens

import android.content.*
import android.graphics.*
import android.media.*
import android.text.*
import android.widget.VideoView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.FileProvider
import com.example.R
import com.example.portraits
import com.example.verses
import java.io.File
import java.nio.ByteBuffer
import kotlinx.coroutines.*

@Composable internal fun Clips(custom:Boolean) {
    val c=LocalContext.current
    val scope=rememberCoroutineScope()
    var quote by remember { mutableStateOf("శుభోదయం") }
    var picture by remember { mutableIntStateOf(portraits.values.first()) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }
    var movie by remember { mutableStateOf<File?>(null) }
    val player=remember { VideoView(c) }
    DisposableEffect(player){onDispose {player.stopPlayback()}}
    fun render(res:Int, captions:List<String>) {
        if(busy) return
        player.stopPlayback()
        movie=null
        busy=true
        error=false
        scope.launch {
            try {
                movie=withContext(Dispatchers.Default){makeMovie(c,res,captions)}
            } catch(cancel:CancellationException){throw cancel}
            catch(e:Exception){error=true}
            finally {busy=false}
        }
    }
    Text("30 సెకన్లు • తంబూరా సంగీతం")
    if(custom) {
        OutlinedTextField(quote,{quote=it.take(80)},label={Text("మీ సందేశం")},singleLine=true)
        portraits.forEach { (name,res)->Action((if(picture==res) "✓ " else "")+name){picture=res} }
        Action("వీడియో తయారు చేయండి"){if(quote.isNotBlank()) render(picture,listOf(quote.trim()))}
    } else {
        listOf(0,1,3).forEachIndexed { i,index ->
            Action(portraits.keys.elementAt(index)+" • శ్లోకం"){render(portraits.values.elementAt(index),verses[i])}
        }
    }
    if(busy) {LinearProgressIndicator();Text("వీడియో సిద్ధమవుతోంది…")}
    if(error) Text("వీడియో సిద్ధం కాలేదు. ఈ ఫోన్‌లో వీడియో ఎన్‌కోడర్ లేదా నిల్వను తనిఖీ చేయండి.")
    movie?.let { f ->
        key(f) {
            AndroidView(factory={player.apply {
                setVideoPath(f.absolutePath)
                setMediaController(android.widget.MediaController(c))
                start()
            }},modifier=Modifier.fillMaxWidth().height(330.dp))
        }
        Action("పంచుకోండి • WhatsApp Status") {
            val uri=FileProvider.getUriForFile(c,c.packageName+".status",f)
            val send=Intent(Intent.ACTION_SEND).setType("video/mp4").putExtra(Intent.EXTRA_STREAM,uri)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            c.startActivity(Intent.createChooser(send,"వీడియో పంచుకోండి"))
        }
    }
}

private fun makeMovie(context:Context,res:Int,rows:List<String>):File {
    val dir=File(context.cacheDir,"status").apply { mkdirs() }
    dir.listFiles()?.filter { it.lastModified()<System.currentTimeMillis()-86400000L }?.forEach { it.delete() }
    val file=File.createTempFile("bhakti",".mp4",dir)
    val w=432
    val h=768
    val src=BitmapFactory.decodeResource(context.resources,res,BitmapFactory.Options().apply{inScaled=false})
    val canvasImage=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888)
    val canvas=Canvas(canvasImage)
    val paint=TextPaint(Paint.ANTI_ALIAS_FLAG).apply {color=Color.WHITE;textSize=28f;isFilterBitmap=true}
    val pixels=IntArray(w*h)
    val codec=MediaCodec.createEncoderByType("video/avc")
    val audio=MediaExtractor()
    val mux=MediaMuxer(file.absolutePath,MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
    try {
        context.resources.openRawResourceFd(R.raw.bhakti_bed).use {
            audio.setDataSource(it.fileDescriptor,it.startOffset,it.length)
        }
        audio.selectTrack(0)
        val music=mux.addTrack(audio.getTrackFormat(0))
        val format=MediaFormat.createVideoFormat("video/avc",w,h).apply {
            setInteger(MediaFormat.KEY_COLOR_FORMAT,MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible)
            setInteger(MediaFormat.KEY_BIT_RATE,700000)
            setInteger(MediaFormat.KEY_FRAME_RATE,2)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL,2)
        }
        codec.configure(format,null,null,MediaCodec.CONFIGURE_FLAG_ENCODE)
        codec.start()
        val info=MediaCodec.BufferInfo()
        var video=-1
        var frame=0
        val deadline=android.os.SystemClock.elapsedRealtime()+90000
        while(true) {
            check(android.os.SystemClock.elapsedRealtime()<deadline)
            val input=if(frame<=60) codec.dequeueInputBuffer(10000) else -1
            if(input>=0) {
                if(frame==60) codec.queueInputBuffer(input,0,0,30000000L,MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                else {
                    canvas.drawColor(Color.rgb(59,19,32))
                    val scale=maxOf(w.toFloat()/src.width,530f/src.height)*(1f+frame/600f)
                    val dx=(w-src.width*scale)/2
                    val dy=(530-src.height*scale)/2
                    canvas.save()
                    canvas.clipRect(0,0,w,530)
                    canvas.drawBitmap(src,null,RectF(dx,dy,w-dx,530-dy),paint)
                    canvas.restore()
                    val layout=StaticLayout.Builder.obtain(rows[frame*rows.size/60],0,rows[frame*rows.size/60].length,paint,w-36)
                        .setAlignment(Layout.Alignment.ALIGN_CENTER).build()
                    canvas.save()
                    canvas.translate(18f,649f-layout.height/2)
                    layout.draw(canvas)
                    canvas.restore()
                    canvasImage.getPixels(pixels,0,w,0,0,w,h)
                    val planes=requireNotNull(codec.getInputImage(input)).planes
                    writeYuv(pixels,w,planes)
                    codec.queueInputBuffer(input,0,w*h*3/2,frame*500000L,0)
                }
                frame++
            }
            val out=codec.dequeueOutputBuffer(info,10000)
            if(out==MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                video=mux.addTrack(codec.outputFormat)
                mux.start()
            } else if(out>=0) {
                if(info.size>0 && info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG==0)
                    mux.writeSampleData(video,requireNotNull(codec.getOutputBuffer(out)),info)
                codec.releaseOutputBuffer(out,false)
                if(info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM!=0) break
            }
        }
        val data=ByteBuffer.allocateDirect(65536)
        while(audio.sampleTime in 0L until 30000000L) {
            data.clear()
            val size=audio.readSampleData(data,0)
            if(size<0) break
            info.set(0,size,audio.sampleTime,0)
            mux.writeSampleData(music,data,info)
            if(!audio.advance()) break
        }
        mux.stop()
        return file
    } finally {
        codec.release()
        audio.release()
        mux.release()
    }
}

private fun writeYuv(rgb:IntArray,w:Int,planes:Array<Image.Plane>) {
    val buffers=planes.map { it.buffer }
    fun put(i:Int,x:Int,y:Int,v:Int) {
        val plane=planes[i]
        buffers[i].put(y*plane.rowStride+x*plane.pixelStride,v.coerceIn(0,255).toByte())
    }
    for(index in rgb.indices) {
        val x=index%w
        val y=index/w
        val pixel=rgb[index]
        val r=Color.red(pixel)
        val g=Color.green(pixel)
        val b=Color.blue(pixel)
        put(0,x,y,16+((66*r+129*g+25*b+128) shr 8))
        if(x%2==0 && y%2==0) {
            put(1,x/2,y/2,128+((-38*r-74*g+112*b+128) shr 8))
            put(2,x/2,y/2,128+((112*r-94*g-18*b+128) shr 8))
        }
    }
}
