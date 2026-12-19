package com.example.qinarmy;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Color;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GamesActivity extends Activity {
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().getDecorView().setSystemUiVisibility(5894 | 1024 | 512);
        setContentView(new ArcadeView(this));
    }

    private static class ArcadeView extends View {
        private final Paint p = new Paint(3);
        private final Handler handler = new Handler();
        private final Random random = new Random();
        private final SharedPreferences prefs;\n        private final Activity hostActivity;
        private int game = 0; // 0 menu, 1 snake, 2 2048
        private int score = 0, bestSnake, best2048;
        private final List<int[]> snake = new ArrayList<>();
        private int dx=1, dy=0, foodX=5, foodY=5;
        private final int[][] board = new int[4][4];
        private boolean over = false, won = false;
        private float downX, downY;
        private final Runnable tick = new Runnable() {
            @Override public void run() {
                if (game==1 && !over) { moveSnake(); invalidate(); handler.postDelayed(this, 220); }
            }
        };

        ArcadeView(Context c) {
            super(c); hostActivity = (Activity) c; setFocusable(true);
            prefs=c.getSharedPreferences("arcade_scores",Context.MODE_PRIVATE);
            bestSnake=prefs.getInt("snake_best",0);
            best2048=prefs.getInt("2048_best",0);
        }
        private void saveBest() {
            if(game==1 && score>bestSnake) bestSnake=score;
            if(game==2 && score>best2048) best2048=score;
            prefs.edit().putInt("snake_best",bestSnake).putInt("2048_best",best2048).apply();
        }
        private void startSnake() {
            handler.removeCallbacks(tick); game=1; score=0; over=false; snake.clear();
            snake.add(new int[]{5,9}); snake.add(new int[]{4,9}); snake.add(new int[]{3,9});
            dx=1;dy=0;placeFood(); handler.postDelayed(tick,220); invalidate();
        }
        private void placeFood() {
            foodX=random.nextInt(12); foodY=random.nextInt(18);
            for(int[] s:snake) if(s[0]==foodX && s[1]==foodY){placeFood();return;}
        }
        private void moveSnake() {
            int[] h=snake.get(0); int nx=h[0]+dx, ny=h[1]+dy;
            if(nx<0||nx>=12||ny<0||ny>=18){endGame();return;}
            boolean eat=nx==foodX&&ny==foodY;
            int limit=snake.size()-(eat?0:1);
            for(int i=0;i<limit;i++) if(snake.get(i)[0]==nx&&snake.get(i)[1]==ny){endGame();return;}
            snake.add(0,new int[]{nx,ny});
            if(eat){score+=10;saveBest();placeFood();} else snake.remove(snake.size()-1);
        }
        private void endGame(){over=true;handler.removeCallbacks(tick);saveBest();}
        private void start2048() {
            handler.removeCallbacks(tick);game=2;score=0;over=false;won=false;
            for(int y=0;y<4;y++) for(int x=0;x<4;x++) board[y][x]=0;
            addTile();addTile();invalidate();
        }
        private void addTile() {
            List<int[]> empty=new ArrayList<>();
            for(int y=0;y<4;y++)for(int x=0;x<4;x++)if(board[y][x]==0)empty.add(new int[]{x,y});
            if(!empty.isEmpty()){int[] a=empty.get(random.nextInt(empty.size()));board[a[1]][a[0]]=random.nextInt(10)==0?4:2;}
        }
        private boolean slide(int dir) {
            boolean changed=false;
            for(int line=0;line<4;line++){
                int[] a=new int[4];
                for(int i=0;i<4;i++){int x=dir==0?i:dir==1?3-i:line;int y=dir==2?i:dir==3?3-i:line;a[i]=board[y][x];}
                int[] b=new int[4];int k=0;
                for(int i=0;i<4;i++)if(a[i]!=0){int v=a[i];if(i<3){int j=i+1;while(j<4&&a[j]==0)j++;if(j<4&&a[j]==v){v*=2;score+=v;a[j]=0;}}b[k++]=v;}
                for(int i=0;i<4;i++){int x=dir==0?i:dir==1?3-i:line;int y=dir==2?i:dir==3?3-i:line;if(board[y][x]!=b[i])changed=true;board[y][x]=b[i];}
            }
            if(changed){addTile();saveBest();if(!canMove())over=true;}
            return changed;
        }
        private boolean canMove(){
            for(int y=0;y<4;y++)for(int x=0;x<4;x++){if(board[y][x]==0)return true;if(x<3&&board[y][x]==board[y][x+1])return true;if(y<3&&board[y][x]==board[y+1][x])return true;}return false;
        }
        @Override protected void onDraw(Canvas c) {
            super.onDraw(c); c.drawColor(Color.rgb(8,18,38));
            float w=getWidth(),h=getHeight();
            p.setColor(Color.WHITE);p.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));p.setTextAlign(Paint.Align.CENTER);
            p.setTextSize(22);c.drawText("QIN ARCADE",w/2,34,p);
            if(game==0){
                p.setTextSize(18);c.drawText("Выберите игру",w/2,h*.30f,p);
                drawButton(c,w,h*.43f,"1  ЗМЕЙКА");
                drawButton(c,w,h*.60f,"2  2048");
                p.setTextSize(12);c.drawText("Рекорд змейки: "+bestSnake,w/2,h*.78f,p);c.drawText("Рекорд 2048: "+best2048,w/2,h*.83f,p);
                c.drawText("Выбор: нажмите 1 или 2",w/2,h*.93f,p);return;
            }
            p.setTextSize(14);c.drawText((game==1?"ЗМЕЙКА":"2048")+"   Очки: "+score,w/2,62,p);
            c.drawText("Рекорд: "+(game==1?bestSnake:best2048),w/2,82,p);
            if(game==1) drawSnake(c,w,h); else draw2048(c,w,h);
            if(over){p.setColor(Color.WHITE);p.setTextSize(21);c.drawText("ИГРА ОКОНЧЕНА",w/2,h*.84f,p);p.setTextSize(13);c.drawText("OK — заново   Назад — меню",w/2,h*.91f,p);}
            else {p.setTextSize(12);p.setColor(Color.LTGRAY);c.drawText(game==1?"Стрелки / 2 4 6 8 — движение":"Стрелки / 2 4 6 8 — ход",w/2,h-12,p);}
        }
        private void drawButton(Canvas c,float w,float y,String s){p.setColor(Color.rgb(29,91,145));c.drawRoundRect(new RectF(18,y-28,w-18,y+20),12,12,p);p.setColor(Color.WHITE);p.setTextSize(18);c.drawText(s,w/2,y+5,p);}
        private void drawSnake(Canvas c,float w,float h){
            float cell=Math.min((w-24)/12f,(h-140)/18f),left=(w-cell*12)/2,top=100;
            p.setColor(Color.rgb(18,39,58));c.drawRect(left,top,left+cell*12,top+cell*18,p);
            p.setColor(Color.rgb(255,190,75));c.drawCircle(left+(foodX+.5f)*cell,top+(foodY+.5f)*cell,cell*.34f,p);
            p.setColor(Color.rgb(72,220,150));for(int[] a:snake)c.drawRoundRect(new RectF(left+a[0]*cell+1,top+a[1]*cell+1,left+(a[0]+1)*cell-1,top+(a[1]+1)*cell-1),3,3,p);
        }
        private void draw2048(Canvas c,float w,float h){
            float cell=Math.min((w-24)/4f,(h-150)/4f),left=(w-cell*4)/2,top=110;
            p.setColor(Color.rgb(55,65,81));c.drawRoundRect(new RectF(left-5,top-5,left+cell*4+5,top+cell*4+5),8,8,p);
            for(int y=0;y<4;y++)for(int x=0;x<4;x++){int v=board[y][x];p.setColor(v==0?Color.rgb(31,43,59):v==2?0xFFE9E3D8:v==4?0xFFE5D6B8:v==8?0xFFF2A66B:v==16?0xFFEB805B:v==32?0xFFE45D43:0xFFB63F83);RectF r=new RectF(left+x*cell+2,top+y*cell+2,left+(x+1)*cell-2,top+(y+1)*cell-2);c.drawRoundRect(r,5,5,p);if(v>0){p.setColor(v<=4?Color.DKGRAY:Color.WHITE);p.setTextSize(v<100?22:17);c.drawText(""+v,r.centerX(),r.centerY()+7,p);}}
        }
        @Override public boolean onTouchEvent(MotionEvent e){
            if(e.getAction()==MotionEvent.ACTION_DOWN){downX=e.getX();downY=e.getY();return true;}
            if(e.getAction()==MotionEvent.ACTION_UP){
                float x=e.getX(),y=e.getY(),dxp=x-downX,dyp=y-downY;
                if(game==0){if(y>getHeight()*.36f&&y<getHeight()*.54f)startSnake();else if(y>=getHeight()*.54f)start2048();}
                else if(Math.abs(dxp)+Math.abs(dyp)>24){int d=Math.abs(dxp)>Math.abs(dyp)?(dxp>0?0:1):(dyp>0?2:3);move(d);}
                invalidate();return true;
            }return true;
        }
        private void move(int d){if(over){if(game==1)startSnake();else start2048();return;}if(game==1){if(d==0&&dx!=-1){dx=1;dy=0;}if(d==1&&dx!=1){dx=-1;dy=0;}if(d==2&&dy!=-1){dx=0;dy=1;}if(d==3&&dy!=1){dx=0;dy=-1;}}else slide(d==0?1:d==1?0:d==2?3:2);invalidate();}
        @Override public boolean onKeyDown(int key,KeyEvent e){
            if(key==KeyEvent.KEYCODE_BACK){handler.removeCallbacks(tick);if(game!=0){game=0;over=false;invalidate();}else hostActivity.finish();return true;}
            if(game==0){if(key==KeyEvent.KEYCODE_1||key==KeyEvent.KEYCODE_DPAD_LEFT){startSnake();return true;}if(key==KeyEvent.KEYCODE_2||key==KeyEvent.KEYCODE_DPAD_RIGHT){start2048();return true;}}
            int d=key==KeyEvent.KEYCODE_DPAD_RIGHT||key==KeyEvent.KEYCODE_6?0:key==KeyEvent.KEYCODE_DPAD_LEFT||key==KeyEvent.KEYCODE_4?1:key==KeyEvent.KEYCODE_DPAD_DOWN||key==KeyEvent.KEYCODE_8?2:key==KeyEvent.KEYCODE_DPAD_UP||key==KeyEvent.KEYCODE_2?3:-1;
            if(d>=0){move(d);return true;}if(key==KeyEvent.KEYCODE_ENTER||key==KeyEvent.KEYCODE_DPAD_CENTER){if(over){if(game==1)startSnake();else start2048();}return true;}return true;
        }
        @Override protected void onDetachedFromWindow(){handler.removeCallbacks(tick);super.onDetachedFromWindow();}
    }
}
