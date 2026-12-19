package com.pryatkiwords.mobile
object GameEngineAdvanced {
 fun currentLevel(c:GameCatalog,s:GameState):WordLevel? = if(s.activeLetters.isNotEmpty()&&s.activeWords.isNotEmpty()) WordLevel(s.activeLetters,s.activeWords,s.activeBonus) else c.levels.getOrNull(s.levelIndex)
 fun comboMultiplier(n:Int):Double = if(n>=5) 2.0 else if(n>=3) 1.5 else 1.0
 fun streakBonus(s:GameState):Int = kotlin.math.round(9*minOf(.5,s.streak.coerceAtLeast(0)*.05)).toInt()
 fun updateStreak(s:GameState,today:String):GameState {
  if(s.lastPlayedDate==today)return s
  val old=runCatching{java.time.LocalDate.parse(s.lastPlayedDate)}.getOrNull()
  val now=runCatching{java.time.LocalDate.parse(today)}.getOrNull()
  val d=if(old!=null&&now!=null)java.time.temporal.ChronoUnit.DAYS.between(old,now).toInt() else 999
  var n=s.streak; var f=s.streakFreezes
  when { old==null->n=1; d==1->{n++;if(n%7==0&&f<2)f++};d==2&&f>0->{n++;f--};d!=0->n=1 }
  return s.copy(streak=n,streakFreezes=f,lastPlayedDate=today)
 }
 fun reveal(c:GameCatalog,s:GameState):TurnResult {
  val l=currentLevel(c,s)?:return TurnResult(s,"error","Нет уровня")
  val w=l.words.firstOrNull{it !in s.found}?:return TurnResult(s,"info","Все слова открыты")
  if(s.revealHints<=0)return TurnResult(s,"error","Нет полных подсказок")
  return TurnResult(s.copy(found=s.found+w,revealHints=s.revealHints-1,totalRevealsUsed=s.totalRevealsUsed+1,totalWords=s.totalWords+1,xp=s.xp+10,levelCompleted=s.found.size+1>=l.words.size,hintsUsedThisLevel=true,combo=0,bookFoundWords=s.bookFoundWords+w),"reveal","Открыто слово: "+w)
 }
}