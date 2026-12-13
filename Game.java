import java.util.Deque;
import java.util.ArrayDeque;
import java.io.IOException;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.BufferedReader;
import java.io.FileWriter;
import java.io.BufferedWriter;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import org.jline.keymap.BindingReader;
import org.jline.keymap.KeyMap;
import org.jline.utils.InfoCmp;

public class Game{

static int score, len=4;
static boolean gameOver, won, win, moved=true;
static int[][] arr=new int[len][len];
static Deque<int[][]> history=new ArrayDeque<>();
static int[] highscores=new int[15];

public static void main(String[] args) throws IOException{
	System.out.print("\u001b[?1049h\u001b[?25l");
	Terminal terminal=TerminalBuilder.builder().system(true).build();
	terminal.puts(InfoCmp.Capability.keypad_xmit);
	terminal.flush();
	String action="";
	try{
	terminal.enterRawMode();
	BindingReader reader = new BindingReader(terminal.reader());
	KeyMap<String> keyMap = new KeyMap<>();
	keyMap.bind("UP", KeyMap.key(terminal, InfoCmp.Capability.key_up));
	keyMap.bind("UP", "w");
	keyMap.bind("UP", "W");
        keyMap.bind("DOWN", KeyMap.key(terminal, InfoCmp.Capability.key_down));
	keyMap.bind("DOWN", "s");
	keyMap.bind("DOWN", "S");
	keyMap.bind("LEFT", KeyMap.key(terminal, InfoCmp.Capability.key_left));
	keyMap.bind("LEFT", "a");
	keyMap.bind("LEFT", "A");	
        keyMap.bind("RIGHT", KeyMap.key(terminal, InfoCmp.Capability.key_right));
	keyMap.bind("RIGHT", "d");
	keyMap.bind("RIGHT", "D");
	keyMap.bind("RESTART", "r");
	keyMap.bind("RESTART", "R");
	keyMap.bind("UNDO", "u");
	keyMap.bind("UNDO", "U");
        keyMap.bind("QUIT", "q");
	keyMap.bind("QUIT", "Q");
	boolean restarting=false, running=true, runningAll=true;
	try(BufferedReader readr=new BufferedReader((new FileReader("highscores")))){
		int i=0;
		for(String line;(line=readr.readLine())!=null && i<15;i++){
			try{
				highscores[i]=Integer.parseInt(line);
			}catch(NumberFormatException e){}
		}
	}catch(FileNotFoundException e){}
	while(runningAll){
	running=true;
	gameOver=false;
	if(restarting){
		win=false;
		won=false;
		arr=new int[len][len];
		score=0;
		spawn(2);
		moved=true;
		history.clear();
		restarting=false;
	}else{
		arr=new int[len][len];
		field();
		action=reader.readBinding(keyMap);
		if(action==null) break;
		switch(action){
			case "QUIT":
				runningAll=false;
				break;
			case "UP":
				restarting=true;
				break;
			case "LEFT":
				len--;
				break;
			case "RIGHT":
				len++;
				break;
		}
		if(len<2) len=16;
		if(len>16) len=2;
		continue;
	}
	while(running){
		gameOver=true;
		if(moved) field();
		for(int x=0, qq=0;x<len && qq==0;x++){
			for(int y=0;y<len;y++){
				if(arr[x][y]==0){
					gameOver=false;
					qq++;
					break;
				}
			}
		}
		if(gameOver){
			for(int x=0, qq=0; x<len && qq==0;x++){
				for(int y=0;y<len;y++){
					if((x==0 && y<len-1) ? (arr[x][y]==arr[x][y+1]) || (arr[x][y]==arr[x+1][y]) : (x==0) ? (arr[x][y]==arr[x+1][y]) : (x<len-1 && y<len-1) ? (arr[x][y]==arr[x+1][y] || arr[x][y]==arr[x][y+1]) : (x<len-1) ? (arr[x][y]==arr[x+1][y]) : (y<len-1) ? (arr[x][y]==arr[x][y+1]) : false){
						gameOver=false;
						qq++;
						break;
					}
				}
			}
		}
		if(gameOver) System.out.printf("\u001B[H\u001B[5;31mGame Over!\u001B[0m\u001B[97m High score: %d\u001B[0m%s", highscores[len-2], "          ");
		if(!won && win){
			System.out.printf("\u001B[H\u001B[5;38;2;237;194;46mYou won!\u001B[0m\u001B[97m High score: %d\u001B[0m%s", highscores[len-2], "          ");
			won=true;
		}
		action=reader.readBinding(keyMap);
		if(action==null){runningAll=false;break;}
		moved=false;
		switch(action){
			case "QUIT":
				running=false;
				break;
			case "UNDO":
				if(!history.isEmpty()){
					score=history.poll()[0][0];
					arr=history.poll();
					moved=true;
				}
				break;
			case "RESTART":
				restarting=true;
				running=false;
				break;
			case "DOWN":
				move(0, len-2, len, 0, len, false, false);
				break;
			case "UP":
				move(0, 1, len, len-1, -1, true, false);
				break;
			case "RIGHT":				
				move(len-2, len-1, -1, 0, len, false, true);
				break;
			case "LEFT":
				move(1, 0, len, len-1, -1, true, true);
				break;
		}
		highscores[len-2]=Math.max(score, highscores[len-2]);
	}
	}
	}finally{
		terminal.puts(InfoCmp.Capability.keypad_local);
		terminal.flush();
		terminal.close();
		System.out.print("\u001b[?1049l\u001b[?25h");
		try(BufferedWriter writer=new BufferedWriter(new FileWriter("highscores"))){
			for(int i : highscores){
				writer.write(String.valueOf(i));
				writer.newLine();
			}
		}
	}
}
static String getColor(int i){
	switch(i){
		case 0: return "38;2;204;192;179;48;2;204;192;179";
		case 2: return "30;48;2;238;228;218";
		case 4: return "30;48;2;237;224;200";
		case 8: return "97;48;2;242;177;121";
		case 16: return "97;48;2;245;149;99";
		case 32: return "97;48;2;246;124;95";
		case 64: return "97;48;2;246;94;59";
		case 128: return "97;48;2;237;207;114";
		case 256: return "97;48;2;237;204;97";
		case 512: return "97;48;2;237;200;80";
		case 1024: return "97;48;2;237;197;63";
		case 2048: return "5;97;48;2;237;194;46";
		default: return "97;48;5;208;40";
	}
}
static void field(){
	StringBuilder result=new StringBuilder("\u001B[1J\u001B[H\u001B[?2026h\u001B[97m" + (gameOver ? ("Score:" + score) : (len+ "x"+len)) + "\tHigh Score:" + highscores[len-2] + "\u001B[0m\n");
	for(int i=1, y=0;i<=(4*len+1);i++){
		if(i%4==1){
			result.append("\u001B[48;2;187;173;160m").append(" ".repeat(8*len)).append("\u001B[0m").append("\n");
			continue;
		}
		if(i%2==0){
			for(int x=0;x<len;x++){
				result.append("\u001B[48;2;187;173;160m \u001B[0m").append("\u001B[").append(getColor(arr[y][x]));
				result.append("m").append(" ".repeat(6)).append("\u001B[0m").append("\u001B[48;2;187;173;160m \u001B[0m");
			}
			if(i%4==0) y++;
		}else{
			for(int x=0;x<len;x++){
				result.append("\u001B[48;2;187;173;160m \u001B[0m").append("\u001B[").append(getColor(arr[y][x]));
				result.append("m").append(" ".repeat((6-String.valueOf(arr[y][x]).length())/2)).append(String.valueOf(arr[y][x]));
				result.append(" ".repeat(6-(6-String.valueOf(arr[y][x]).length())/2-String.valueOf(arr[y][x]).length())).append("\u001B[0m").append("\u001B[48;2;187;173;160m \u001B[0m");
			}
		}
		result.append("\n");
	}
	result.append("\u001B[?2026l");
	System.out.print(result);
}
static int[][] snapshot(){
	int[][] Arr=new int[len][len];
	for(int it=0;it<len;it++){
		Arr[it]=arr[it].clone();
	}
	return Arr;
}
static void spawn(int qend){
	for(int it, jt, ct, q=0;q<qend;){
		it=(int) ((Math.random())*(len));
		jt=(int) ((Math.random())*(len));
		ct=(int) ((Math.random())*(101));
		if (arr[it][jt]==0){
			arr[it][jt]=(ct<10) ? 4 : 2;
			q++;
		}
	}
	
}
static void move(int i, int j, int ie, int je, int ze, boolean reverse, boolean horizontalReverse){
	int c=0;
	int[][] check=new int[len][len];
	int[][] event=snapshot();
	int[][] sqr={{score}};
	for(int x=i;(horizontalReverse) ? (reverse) ? x<ie : x>ie : x<ie; x += horizontalReverse ? (reverse) ? 1 : -1 : 1){
		for(int y=j;(reverse) ? y<=je : y>=je;y += reverse ? 1 : -1){
			if(arr[y][x]!=0){
			for(int z = ((horizontalReverse) ? (reverse) ? x-1 : x+1 : (reverse) ? y-1 : y+1);(reverse) ? z>ze : z<ze;){
				c=z;
				if (horizontalReverse ? arr[y][z]==0 : arr[z][x]==0){
					z += reverse ? -1 : 1;
				}else if(horizontalReverse ? (arr[y][z]==arr[y][x] && check[y][z]!=-1) : (arr[z][x]==arr[y][x] && check[z][x]!=-1)){
					break;
				}else{
					c+=reverse ? 1 : -1;
					break;
				}
			}
			if(horizontalReverse ? c!=x : c!=y){
				if(arr[c][x]==arr[y][x] && !horizontalReverse){
					check[c][x] = -1;
					score += 2*arr[c][x];
				}else if(arr[y][c]==arr[y][x] && horizontalReverse){
					check[y][c] = -1;
					score += 2*arr[y][c];
				}
				if(!horizontalReverse){
				arr[c][x]+=arr[y][x];
				if(arr[c][x]==2048 && !won) win=true;
				}else{
				arr[y][c]+=arr[y][x];
				if(arr[y][c]==2048 && !won) win=true;
				}
				arr[y][x]=0;
				moved=true;
			}
			}
		}
	}
	if(moved){
		spawn(1);
		history.push(event);
		history.push(sqr);
	}
}
}
