package com.example.proyectokotlin

import androidx.compose.foundation.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.gestures.detectTapGestures
import kotlinx.coroutines.delay


@Composable fun App(){
 val database=remember{createLuminaDatabase()}; val repo=remember{LuminaRepository(database)}; val scope=rememberCoroutineScope(); val chat=remember{ChatStateHolder(ChatRepository(database),scope)}; val history by repo.observeHistory().collectAsState(emptyList()); val plan by repo.observeSafetyPlan().collectAsState(SafetyPlan()); val scheduler=remember{GentleReminderScheduler()}; var screen by remember{mutableStateOf(Screen.Home)};var energy by remember{mutableStateOf(Energy.Low)};val done=remember{mutableStateListOf<String>()};var reminders by remember{mutableStateOf(scheduler.isEnabled())};var support by remember{mutableStateOf(false)}
 MaterialTheme{Surface(Modifier.fillMaxSize(),color=Cream,contentColor=Ink){BoxWithConstraints{val desktop=maxWidth>=840.dp;Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)){Header(screen,desktop,{screen=it}){support=true};when(screen){Screen.Home->if(desktop)DesktopHome(energy,{energy=it},done,{toggle(done,it)},history,{repo.saveDays(generateDemo14Days())},reminders,{reminders=it;scheduler.setEnabled(it)},{screen=Screen.CheckIn},{screen=Screen.Plan})else Page{HomeContent(energy,{energy=it},done,{toggle(done,it)},history,{repo.saveDays(generateDemo14Days())},reminders,{reminders=it;scheduler.setEnabled(it)},{screen=Screen.CheckIn},{screen=Screen.Plan})};Screen.Insights->Page{InsightsContent(history,done.size)};Screen.CheckIn->Centered(desktop){CheckIn{screen=Screen.Home}};Screen.Grounding->Centered(desktop){Grounding()};Screen.Plan->Centered(desktop){PlanEditor(plan,repo::saveSafetyPlan)};Screen.AiMode->ChatScreen(chat)}};if(support)SupportDialog(plan){support=false}}}}
}
private fun toggle(done:MutableList<String>,title:String){if(title in done)done.remove(title)else done.add(title)}

@Composable private fun Header(current:Screen,desktop:Boolean,go:(Screen)->Unit,support:()->Unit)=Column(Modifier.fillMaxWidth().padding(horizontal=24.dp,vertical=14.dp)){
 Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){Text("✦ lumina",color=Lavender,fontWeight=FontWeight.Bold,fontSize=25.sp,maxLines=1,softWrap=false,overflow=TextOverflow.Ellipsis,modifier=Modifier.weight(1f));if(desktop)Nav(current,true,go,support)else Text("♡ Support",color=Lavender,fontWeight=FontWeight.Bold,modifier=Modifier.background(Peach,RoundedCornerShape(18.dp)).clickable{support()}.padding(10.dp))}
 if(!desktop)Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top=8.dp),horizontalArrangement=Arrangement.spacedBy(5.dp)){NavItems(current,false,go)}
}
@Composable private fun Nav(current:Screen,desktop:Boolean,go:(Screen)->Unit,support:()->Unit)=Row(verticalAlignment=Alignment.CenterVertically){NavItems(current,desktop,go);Text("♡ Support",color=Lavender,fontWeight=FontWeight.Bold,modifier=Modifier.background(Peach,RoundedCornerShape(18.dp)).clickable{support()}.padding(10.dp))}
@Composable private fun NavItems(current:Screen,desktop:Boolean,go:(Screen)->Unit){val pages=if(desktop)listOf(Screen.Home to "Today",Screen.Grounding to "Breathe",Screen.AiMode to "Modo IA",Screen.Plan to "Plan")else listOf(Screen.Home to "Today",Screen.Insights to "Insights",Screen.Grounding to "Breathe",Screen.AiMode to "Modo IA",Screen.Plan to "Plan");pages.forEach{(s,l)->Text(l,color=if(s==current)Lavender else Muted,fontWeight=if(s==current)FontWeight.Bold else FontWeight.Medium,modifier=Modifier.clickable{go(s)}.padding(horizontal=9.dp,vertical=8.dp))}}
@Composable private fun Page(content:@Composable ColumnScope.()->Unit)=Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal=24.dp).padding(bottom=32.dp).widthIn(max=850.dp).wrapContentWidth(Alignment.CenterHorizontally),content=content)
@Composable private fun Centered(desktop:Boolean,content:@Composable ColumnScope.()->Unit)=Box(Modifier.fillMaxSize(),contentAlignment=Alignment.TopCenter){Column(Modifier.fillMaxWidth().widthIn(max=if(desktop)560.dp else 850.dp).verticalScroll(rememberScrollState()).padding(horizontal=24.dp),content=content)}
@Composable private fun DesktopHome(e:Energy,se:(Energy)->Unit,done:List<String>,toggle:(String)->Unit,h:List<DayRecord>,load:()->Unit,r:Boolean,sr:(Boolean)->Unit,ci:()->Unit,plan:()->Unit)=Box(Modifier.fillMaxSize().padding(horizontal=24.dp),contentAlignment=Alignment.TopCenter){Row(Modifier.fillMaxSize().widthIn(max=1200.dp),horizontalArrangement=Arrangement.spacedBy(28.dp)){Column(Modifier.weight(1.1f).fillMaxHeight().verticalScroll(rememberScrollState())){HomeContent(e,se,done,toggle,h,load,r,sr,ci,plan)};Column(Modifier.weight(.9f).fillMaxHeight().verticalScroll(rememberScrollState())){InsightsContent(h,done.size)}}}
@Composable private fun HomeContent(e:Energy,se:(Energy)->Unit,done:List<String>,toggle:(String)->Unit,h:List<DayRecord>,load:()->Unit,r:Boolean,sr:(Boolean)->Unit,ci:()->Unit,plan:()->Unit){Spacer(Modifier.height(20.dp));if(h.isEmpty())DemoBanner(load);Text("Good morning, friend.",fontSize=30.sp,fontWeight=FontWeight.Bold);Text("There is no rush. What feels possible today?",color=Muted);Spacer(Modifier.height(20.dp));Text("YOUR ENERGY",color=Lavender,fontWeight=FontWeight.Bold,fontSize=12.sp);Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){Energy.entries.forEach{x->Card(Modifier.weight(1f).clickable{se(x)},shape=RoundedCornerShape(18.dp),colors=CardDefaults.cardColors(containerColor=if(x==e)Lavender else Color.White)){Column(Modifier.padding(12.dp),horizontalAlignment=Alignment.CenterHorizontally){Text(x.label,color=if(x==e)Color.White else Ink,fontWeight=FontWeight.Bold)}}}};Spacer(Modifier.height(18.dp));Card(Modifier.fillMaxWidth().clickable{ci()},shape=RoundedCornerShape(22.dp),colors=CardDefaults.cardColors(containerColor=Peach)){Column(Modifier.padding(18.dp)){Text("A tiny check-in",fontWeight=FontWeight.Bold,fontSize=18.sp);Text("How are you feeling right now?",color=Muted)}};Spacer(Modifier.height(22.dp));Text("A few things for ${e.label.lowercase()} energy",fontSize=20.sp,fontWeight=FontWeight.Bold);Text(e.hint,color=Muted);tasks.filter{it.energy==e}.forEach{Task(it,it.title in done){toggle(it.title)}};Text(if(done.isEmpty())"Small steps count. You only need to choose one." else "${done.size} small win${if(done.size==1)"" else "s"} today — that matters.",color=Lavender,fontWeight=FontWeight.Medium);Spacer(Modifier.height(16.dp));Row(verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text("Gentle reminders",fontWeight=FontWeight.Bold);Text("A small invitation, never a demand.",color=Muted,fontSize=13.sp)};Switch(r,sr)};Text("Create your personal safety plan",color=Lavender,fontWeight=FontWeight.Bold,modifier=Modifier.padding(vertical=18.dp).clickable{plan()})}
@Composable private fun DemoBanner(load:()->Unit)=Card(Modifier.fillMaxWidth().padding(bottom=16.dp),shape=RoundedCornerShape(20.dp),colors=CardDefaults.cardColors(containerColor=SoftLavender)){Row(Modifier.padding(16.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text("A gentle starting point",fontWeight=FontWeight.Bold);Text("Explore a private 14-day example whenever you like.",color=Muted,fontSize=13.sp)};Text("Load Demo Data",color=Lavender,fontWeight=FontWeight.Bold,modifier=Modifier.clickable{load()}.padding(8.dp))}}
@Composable private fun Task(t:MicroTask,done:Boolean,toggle:()->Unit)=Card(Modifier.fillMaxWidth().padding(vertical=4.dp).clickable{toggle()},shape=RoundedCornerShape(18.dp),colors=CardDefaults.cardColors(containerColor=if(done)Sage else Color.White)){Row(Modifier.padding(15.dp),verticalAlignment=Alignment.CenterVertically){Text(if(done)"✓" else "○",color=Lavender,fontSize=22.sp);Spacer(Modifier.width(12.dp));Column(Modifier.weight(1f)){Text(t.title,fontWeight=FontWeight.SemiBold);Text(t.detail,color=Muted,fontSize=13.sp)};Text(if(done)"Done" else "Start",color=Lavender)}}
@Composable private fun InsightsContent(h:List<DayRecord>,completed:Int){Spacer(Modifier.height(26.dp));Text("Your gentle patterns",fontSize=28.sp,fontWeight=FontWeight.Bold);Text("Not a scorecard — just a little perspective.",color=Muted);Spacer(Modifier.height(18.dp));Surface(Modifier.fillMaxWidth(),shape=RoundedCornerShape(16.dp),color=Color(0xFFFCFBF9),border=BorderStroke(1.dp,Color(0xFFEFECE6))){Column(Modifier.padding(20.dp)){Text("Mood & small actions",fontWeight=FontWeight.Bold,fontSize=18.sp);if(h.isEmpty())Text("Load the optional demo from Today to see a calm, private example.",color=Muted,modifier=Modifier.padding(top=12.dp))else{val p=CorrelationMath.calculatePearson(h);GentlePatternsChart(h);Spacer(Modifier.height(10.dp));Text(correlationMessage(p),color=Lavender,fontWeight=FontWeight.SemiBold,fontSize=14.sp);Text("A gentle pattern, never a judgment.",color=Muted,fontSize=13.sp)}};Spacer(Modifier.height(14.dp));Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(12.dp)){Stat("$completed","wins today",SoftLavender,Modifier.weight(1f));Stat("${h.size}","days held",Sage,Modifier.weight(1f))}}}

@Composable private fun GentlePatternsChart(records:List<DayRecord>){
 BoxWithConstraints(Modifier.fillMaxWidth().padding(top=12.dp)){
  val wide=maxWidth>=600.dp
  var range by remember{mutableIntStateOf(7)}
  val shown=if(wide)records.takeLast(14) else records.takeLast(range)
  var selected by remember{mutableStateOf<DayRecord?>(null)}
  LaunchedEffect(shown){if(selected !in shown)selected=null}
  Column{
   if(!wide)Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.End){RangePill("7d",range==7){range=7};RangePill("14d",range==14){range=14}}
   selected?.let{Text("${it.date} · Mood ${it.mood}/5 · ${it.tasksCompleted} small actions",color=Muted,fontSize=12.sp,modifier=Modifier.padding(bottom=6.dp))}
   Box(Modifier.fillMaxWidth().height(if(wide)210.dp else 170.dp)){
    Canvas(Modifier.fillMaxSize().pointerInput(shown){detectTapGestures{tap->
     if(shown.isNotEmpty()){
      val horizontalPadding=16.dp.toPx()
      val slot=(size.width-horizontalPadding*2)/shown.size
      val index=((tap.x-horizontalPadding)/slot).toInt().coerceIn(0,shown.lastIndex)
      selected=shown[index]
     }
    }}){
     if(shown.isEmpty())return@Canvas
     val horizontalPadding=16.dp.toPx()
     val labelSpace=24.dp.toPx()
     val top=8.dp.toPx()
     val bottom=size.height-labelSpace
     val chartHeight=(bottom-top).coerceAtLeast(1f)
     val slot=(size.width-horizontalPadding*2)/shown.size
     val maxTasks=shown.maxOf{it.tasksCompleted}.coerceAtLeast(1)
     val barArea=chartHeight*.45f
     val moodBottom=top+chartHeight*.55f
     val points=shown.mapIndexed{index,record->
      Offset(horizontalPadding+slot*(index+.5f),top+(5-record.mood.coerceIn(1,5))/4f*(moodBottom-top))
     }
     shown.forEachIndexed{index,record->
      val center=horizontalPadding+slot*(index+.5f)
      val barWidth=(slot*.56f).coerceAtMost(32.dp.toPx())
      val barHeight=record.tasksCompleted.coerceAtLeast(0).toFloat()/maxTasks*barArea
      drawRoundRect(if(selected==record)Color(0xFFB8D8C8) else Color(0xFFDCECE4),Offset(center-barWidth/2,bottom-barHeight),androidx.compose.ui.geometry.Size(barWidth,barHeight),CornerRadius(8.dp.toPx(),8.dp.toPx()))
     }
     if(points.size>1){
      val line=Path().apply{moveTo(points.first().x,points.first().y);for(index in 0 until points.lastIndex){val a=points[index];val b=points[index+1];val middle=(a.x+b.x)/2; cubicTo(middle,a.y,middle,b.y,b.x,b.y)}}
      val area=Path().apply{addPath(line);lineTo(points.last().x,moodBottom);lineTo(points.first().x,moodBottom);close()}
      drawPath(area,Brush.verticalGradient(listOf(Color(0x40EAE6F7),Color.Transparent),top,moodBottom))
      drawPath(line,Color(0xFF6B669E),style=Stroke(2.5.dp.toPx()))
     }
     points.forEach{point->drawCircle(Color(0xFF56508A),4.dp.toPx(),point);drawCircle(Color.White,4.dp.toPx(),point,style=Stroke(1.5.dp.toPx()))}
    }
    Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(start=16.dp,end=16.dp,bottom=2.dp)){shown.forEach{record->Box(Modifier.weight(1f),contentAlignment=Alignment.Center){Text(record.date.takeLast(2),color=Color(0xFF8E8E93),fontSize=11.sp)}}}
   }
  }
 }
}
@Composable private fun RangePill(label:String,active:Boolean,onClick:()->Unit)=Text(label,color=if(active)Color(0xFF56508A) else Muted,fontSize=12.sp,fontWeight=FontWeight.SemiBold,modifier=Modifier.padding(start=4.dp).background(if(active)Color(0xFFEAE6F7) else Color.Transparent,RoundedCornerShape(14.dp)).clickable{onClick()}.padding(horizontal=9.dp,vertical=5.dp))
private fun correlationMessage(value:Double)=when{value>=.45->"Days with more small actions tend to align with a brighter mood";value<=-.45->"Your mood and small actions are moving in different ways lately";else->"Your days are taking their own gentle shape"}
@Composable private fun Stat(v:String,l:String,c:Color,m:Modifier)=Card(m,shape=RoundedCornerShape(18.dp),colors=CardDefaults.cardColors(containerColor=c)){Column(Modifier.padding(16.dp)){Text(v,color=Lavender,fontSize=24.sp,fontWeight=FontWeight.Bold);Text(l,color=Muted,fontSize=13.sp)}}
@Composable private fun CheckIn(close:()->Unit){var mood by remember{mutableIntStateOf(3)};Spacer(Modifier.height(30.dp));Text("How is your inner weather?",fontSize=27.sp,fontWeight=FontWeight.Bold);Text("Tap a feeling. No words needed.",color=Muted);Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){(1..5).forEach{x->Button({mood=x},Modifier.weight(1f),colors=ButtonDefaults.buttonColors(containerColor=if(x==mood)Lavender else SoftLavender)){Text("$x")}}};Spacer(Modifier.height(20.dp));Button(close,Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Lavender)){Text("Save this gentle moment")}}
@Composable private fun Grounding(){
 var step by remember{mutableIntStateOf(0)}; var isInhaling by remember{mutableStateOf(true)}
 val scale by animateFloatAsState(if(isInhaling)1f else .78f,animationSpec=tween(4000,easing=FastOutSlowInEasing),label="breathing scale")
 LaunchedEffect(Unit){while(true){delay(4000);isInhaling=!isInhaling}}
 val steps=listOf("5 things you can see","4 things you can feel","3 things you can hear","2 things you can smell","1 thing you can taste")
 Spacer(Modifier.height(30.dp));Text("Come back to this moment",fontSize=28.sp,fontWeight=FontWeight.Bold);Text("A 5–4–3–2–1 grounding pause",color=Muted);Spacer(Modifier.height(26.dp))
 Box(Modifier.fillMaxWidth().height(300.dp),contentAlignment=Alignment.Center){Box(Modifier.size(292.dp).clip(CircleShape).background(SoftLavender.copy(alpha=.65f)));Box(Modifier.size(270.dp).graphicsLayer(scaleX=scale,scaleY=scale).clip(CircleShape).background(SoftLavender),contentAlignment=Alignment.Center){Column(Modifier.padding(28.dp),horizontalAlignment=Alignment.CenterHorizontally){Text(if(isInhaling)"Inhale..." else "Exhale...",color=Lavender,fontSize=24.sp,fontWeight=FontWeight.Bold);Spacer(Modifier.height(10.dp));Text(steps[step],fontSize=20.sp,fontWeight=FontWeight.Bold);Text("Look around slowly. There is no right answer.",color=Muted,fontSize=13.sp)}}}
 Spacer(Modifier.height(24.dp));Box(Modifier.fillMaxWidth(),contentAlignment=Alignment.Center){Button({step=(step+1)%5},Modifier.widthIn(max=320.dp).fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Lavender)){Text(if(step==4)"Begin again, gently" else "I found one  →")}}
}
@Composable private fun PlanEditor(p:SafetyPlan,save:(SafetyPlan)->Unit){var d by remember(p){mutableStateOf(p.distractions)};var places by remember(p){mutableStateOf(p.safePlaces)};var n by remember(p){mutableStateOf(p.trustedContactName)};var phone by remember(p){mutableStateOf(p.trustedContactPhone)};Spacer(Modifier.height(28.dp));Text("Personal safety plan",fontSize=28.sp,fontWeight=FontWeight.Bold);Text("You can fill this in during a calmer moment. It stays on this device.",color=Muted);Field("Things that help distract me",d){d=it};Field("Places where I feel safer",places){places=it};Field("Trusted contact name",n){n=it};Field("Trusted contact phone",phone){phone=it};Button({save(SafetyPlan(d,places,n,phone))},Modifier.fillMaxWidth().padding(top=16.dp),colors=ButtonDefaults.buttonColors(containerColor=Lavender)){Text("Save gently")}}
@Composable private fun Field(l:String,v:String,c:(String)->Unit){Text(l,fontWeight=FontWeight.SemiBold,modifier=Modifier.padding(top=14.dp,bottom=6.dp));OutlinedTextField(v,c,Modifier.fillMaxWidth())}
@Composable private fun SupportDialog(p:SafetyPlan,dismiss:()->Unit){var country by remember{mutableStateOf(CrisisCountry.Peru)};AlertDialog(onDismissRequest=dismiss,containerColor=Cream,title={Text("You deserve support",fontWeight=FontWeight.Bold)},text={Column{Text("You do not have to carry a hard moment alone. If you are in immediate danger, call local emergency services now.",color=Muted);if(p.trustedContactPhone.isNotBlank()){Text(p.trustedContactName.ifBlank{"Trusted contact"},fontWeight=FontWeight.Bold);Row{TextButton({SupportActions.call(p.trustedContactPhone)}){Text("Call")};TextButton({SupportActions.message(p.trustedContactPhone)}){Text("Write")}}};CrisisCountry.entries.forEach{x->Text(x.label,color=if(x==country)Lavender else Muted,modifier=Modifier.clickable{country=x}.padding(vertical=4.dp))};Text(country.description,color=Muted);if(country.number.isNotBlank())TextButton({SupportActions.call(country.number)}){Text("Call ${country.number}")}}},confirmButton={TextButton(dismiss){Text("Close",color=Lavender)}})}

@Composable private fun ChatScreen(state: ChatStateHolder) {
    val messages by state.messages.collectAsState()
    val loading by state.isLoading.collectAsState()
    val error by state.error.collectAsState()
    var draft by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Modo IA", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text("Un espacio para conversar con calma.", color = Muted)
            }
            if (messages.isNotEmpty()) TextButton({ state.clearHistory() }) { Text("Limpiar", color = Lavender) }
        }
        if (error != null) {
            Text(error!!, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(vertical = 8.dp))
        }
        if (messages.isEmpty() && !loading) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("¿Qué te gustaría explorar hoy?", color = Muted)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages.size) { index -> ChatBubble(messages[index]) }
                if (loading) item { Text("La IA está escribiendo…", color = Muted, modifier = Modifier.padding(12.dp)) }
            }
        }
        Row(Modifier.fillMaxWidth().padding(bottom = 16.dp), verticalAlignment = Alignment.Bottom) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Escribe un mensaje") },
                enabled = !loading,
                maxLines = 4
            )
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = { state.send(draft); draft = "" },
                enabled = draft.isNotBlank() && !loading,
                colors = ButtonDefaults.buttonColors(containerColor = Lavender)
            ) { Text("Enviar") }
        }
    }
}

@Composable private fun ChatBubble(message: ChatMessage) {
    val user = message.role == ChatRole.User
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (user) Arrangement.End else Arrangement.Start) {
        Card(
            modifier = Modifier.widthIn(max = 600.dp),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = if (user) Lavender else SoftLavender)
        ) {
            Text(
                message.content,
                color = if (user) Color.White else Ink,
                modifier = Modifier.padding(14.dp)
            )
        }
    }
}
