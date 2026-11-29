import javafx.animation.*;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;


import java.util.*;

public class Main extends Application {

    class Edge {
        int dest, wt;

        Edge(int d, int w) {
            dest = d;
            wt = w;
        }
    }
    int n = 6;
    int V = 6;
    ArrayList<ArrayList<Edge>> adj = new ArrayList<>();
    List<List<Edge>> g = (List)adj;
    HashSet<String> mstSet = new HashSet<>();
    Set<String> mst = mstSet;

    void buildGraph() {
        for(int i=0; i<n; i++){
            adj.add(new ArrayList<>());
        }
        addEdge(0, 1, 2);
        addEdge(0, 2, 2);
        addEdge(1, 2, 2);
        addEdge(1, 3, 3);
        addEdge(2, 4, 3);
        addEdge(3, 5, 2);
        addEdge(4, 5, 2);
    }
    void addEdge(int u, int v, int w){
        adj.get(u).add(new Edge(v, w));
        adj.get(v).add(new Edge(u, w));
    }
    void primMST() {// Find mst using Prim's algorithm and store edges in mstSet
        boolean visited[] = new boolean[n];
        PriorityQueue<int[]> pq = new PriorityQueue<>((x, y) -> x[2] - y[2]);//creates min heap,stores node,parent and weight
        pq.add(new int[]{0, -1, 0});
        while(!pq.isEmpty()) {
            int temp[] = pq.poll();
            int node = temp[0];
            int parent = temp[1];
            if(visited[node]) continue;
            visited[node] = true;
            if(parent != -1)
                mstSet.add(parent + "-" + node);
            for(Edge e : adj.get(node)){
                if(!visited[e.dest]){
                    pq.add(new int[]{e.dest, node, e.wt});
                }
            }
        }
    }
    ArrayList<Integer> dijkstra(int src, int dest) {
        int dist[] = new int[n];
        int par[] = new int[n];
        for(int i=0; i<n; i++){
            dist[i] = Integer.MAX_VALUE;
            par[i] = -1;
        }
        dist[src] = 0;
        PriorityQueue<int[]> pq = new PriorityQueue<>((x,y) -> x[1]-y[1]);// priority queue to stores node and distance
        pq.add(new int[]{src, 0});
        while(!pq.isEmpty()){
            int u = pq.poll()[0];
            for(Edge e : adj.get(u)){
                if(dist[u] + e.wt < dist[e.dest]){
                    dist[e.dest] = dist[u] + e.wt;
                    par[e.dest] = u;
                    pq.add(new int[]{e.dest, dist[e.dest]});
                 }
             }
        }
        ArrayList<Integer> path = new ArrayList<>();// path reconstruction
        for(int v = dest; v != -1; v = par[v]){
            path.add(v);
        }
        Collections.reverse(path);
        return path;
    }
    int bfsDist(int src, int dest){
    while(vampire==village || bfsDist(vampire,player)<2);// so that vamp spawns 2 nodes away from player
        Queue<Integer> q = new LinkedList<>();
        boolean vis[] = new boolean[n];
        int dist[] = new int[n];
        vis[src] = true;
        q.add(src);
        while(!q.isEmpty()){
            int u = q.poll();
            if(u == dest) return dist[u];
            for(Edge e : adj.get(u)){
                if(!vis[e.dest]){
                    vis[e.dest] = true;
                    dist[e.dest] = dist[u]+1;
                    q.add(e.dest);
                }
            }
        }
        return -1;
    }


    void generatePositions(){
        double centerX = 400;
        double centerY = 300;
        double radius = 220;

        int minDist = 100;

        Random rand = new Random();


        List<Integer> nodes = new ArrayList<>();// creates node list and shuffle to randomize positions
        for(int i = 0; i < V; i++) nodes.add(i);
        Collections.shuffle(nodes);

        for(int i = 0; i < V; i++){

            int node = nodes.get(i);

            boolean valid;

            do{
                valid = true;

                double angle = (2 * Math.PI * i / V) + rand.nextDouble()*0.5;
                double r = radius + rand.nextInt(40) - 20;

                double x = centerX + r * Math.cos(angle);// convert polar to cartesian
                double y = centerY + r * Math.sin(angle);


                for(int j = 0; j < i; j++){
                    int prev = nodes.get(j);

                    double dx = x - pos[prev][0];
                    double dy = y - pos[prev][1];

                    if(Math.sqrt(dx*dx + dy*dy) < minDist){// reject pos if too close
                        valid = false;
                        break;
                    }
                }

                if(valid){
                    pos[node][0] = x;
                    pos[node][1] = y;
                }

            } while(!valid);
        }
    }

    void showLevelComplete(){// when level 1 is completed
        Text msg = new Text(240, 300, "LEVEL 1 COMPLETE!");
        msg.setFill(Color.CYAN);
        msg.setFont(Font.font(26));

        DropShadow glow = new DropShadow(30, Color.CYAN);
        msg.setEffect(glow);

        root.getChildren().add(msg);


        ScaleTransition st = new ScaleTransition(Duration.millis(600), msg);
        st.setFromX(0.5);
        st.setFromY(0.5);
        st.setToX(1.4);
        st.setToY(1.4);
        st.setAutoReverse(true);
        st.setCycleCount(2);
        st.play();


        PauseTransition delay = new PauseTransition(Duration.seconds(2));
        delay.setOnFinished(e -> {
            setLevel(2);
        });

        delay.play();
    }


    Pane root=new Pane();
    Circle pNode, vNode;
    Text status=new Text();
    double[][] pos = new double[V][2];
    void draw(){// draws entire game screen
        root.getChildren().clear();
        Text title=new Text(250,40,"VAMPIRE GRAPH GAME");
        title.setFill(Color.CYAN);
        title.setFont(Font.font(22));
        title.setEffect(new DropShadow(20,Color.CYAN));
        root.getChildren().add(title);
        for(int u=0;u<V;u++){
            for(Edge e:g.get(u)){
                int v=e.dest;
                if(u<v){
                    boolean isMST = mst.contains(u+"-"+v) || mst.contains(v+"-"+u);

                    Line l = new Line(pos[u][0], pos[u][1], pos[v][0], pos[v][1]);

                    if(isMST){
                        l.setStroke(Color.LIME);// looks greener if edge is in mst
                        l.setStrokeWidth(6);
                    }else{
                        l.setStroke(Color.web("#3a506b"));
                        l.setStrokeWidth(3);
                    }
                    Text wt=new Text((pos[u][0]+pos[v][0])/2,(pos[u][1]+pos[v][1])/2,""+e.wt);
                    wt.setFill(Color.GOLD);
                    root.getChildren().addAll(l,wt);
                }
            }
        }
        for(int i=0;i<V;i++){
            Circle c=new Circle(pos[i][0],pos[i][1],30);
            if
            (i==village)c.setFill(Color.LIMEGREEN);
            else
                c.setFill(Color.DODGERBLUE);
            c.setEffect(new DropShadow(20,Color.CYAN));
            int node=i;
            c.setOnMouseClicked(e->move(node));
            Text t=new Text(pos[i][0]-6,pos[i][1]+6,""+i);
            t.setFill(Color.WHITE);
            root.getChildren().addAll(c,t);
        }
        pNode = new Circle(pos[player][0], pos[player][1], 10, Color.YELLOW);
        root.getChildren().add(pNode);
        if(level==2){
            vNode = new Circle(pos[vampire][0] - 8, pos[vampire][1] - 8, 10, Color.RED);
            root.getChildren().add(vNode);
        }
        status.setFill(Color.WHITE);
        status.setLayoutX(20);
        status.setLayoutY(580);
        root.getChildren().add(status);
        update();
    }
    void animate(Circle c,int from,int to){
        TranslateTransition t=new TranslateTransition(Duration.millis(300),c);
        t.setToX(pos[to][0]-pos[from][0]);
        t.setToY(pos[to][1]-pos[from][1]);
        t.play();
        t.setOnFinished(e->{
            c.setTranslateX(0);
            c.setTranslateY(0);
            c.setCenterX(pos[to][0]);
            c.setCenterY(pos[to][1]);
        });
    }
    void showGameOver(){
        Text over=new Text(260,300,"GAME OVER");
        over.setFill(Color.RED);
        root.getChildren().add(over);
    }
    void showWinScreen(){
        Text win = new Text(260, 300, "YOU WIN!");
        win.setFill(Color.LIMEGREEN);
        win.setFont(Font.font(30));

        DropShadow glow = new DropShadow(30, Color.LIME);
        win.setEffect(glow);

        root.getChildren().add(win);


        ScaleTransition scale = new ScaleTransition(Duration.millis(600), win);
        scale.setFromX(0.5);
        scale.setFromY(0.5);
        scale.setToX(1.5);
        scale.setToY(1.5);
        scale.setCycleCount(2);
        scale.setAutoReverse(true);


        Timeline pulse = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(glow.radiusProperty(), 10)),
                new KeyFrame(Duration.millis(600),
                        new KeyValue(glow.radiusProperty(), 40))
        );
        pulse.setAutoReverse(true);
        pulse.setCycleCount(4);

        scale.play();
        pulse.play();
    }
    void update(){
        status.setText("F1:MST F2:Escape|0-5Move|R Reset");
    }


    int player=0,vampire=3,village=5,level=1;
    boolean gameOver=false;
    void reset(){
        gameOver=false;
        player=0;

        adj.clear();
        mst.clear();

        buildGraph();
        primMST();

        generatePositions();

        Random r=new Random();
        do{
            vampire=r.nextInt(V);
        }
        while(vampire==village || bfsDist(vampire,player)<2);

        draw();
    }
    void setLevel(int l){
        level=l;
        reset();
    }
    void move(int target)// handles the player movement 
    {
        if(gameOver)
            return;
        if(target==player)
        {if(level==2)
            vampMove();
            return;
        }
        boolean ok=false;
        for(Edge e:g.get(player))
            if(e.dest==target)
                ok=true;
        if(!ok){
            status.setText("Not adjacent!");
            return;
        }
        if(level==1){
            boolean m=mst.contains(player+"-"+target)||mst.contains(target+"-"+player);
            if(!m){
                status.setText("Only MST path!");
                return;
            }
        }
        animate(pNode,player,target);
        player=target;
        if(player==village){
            gameOver = true;

            if(level == 1){
                showLevelComplete();
            } else {
                showWinScreen();
            }
            return;
        }
        if(level==2) vampMove();
    }

    void vampMove()
    {
        List<Integer> path=dijkstra(vampire,player);
        if(path.size()>1)
        {
            int next=path.get(1);
            animate(vNode,vampire,next);
            vampire=next;
        }
        if(vampire==player){
            status.setText("YOU LOST! Press R");
            gameOver=true;
            showGameOver();
        }
    }

    @Override
    public void start(Stage s){
        buildGraph();
        primMST();

        generatePositions();
        Scene scene=new Scene(root,820,620,Color.web("#0b132b"));

        root.setFocusTraversable(true);
        root.requestFocus();

        scene.setOnMouseClicked(e -> root.requestFocus());

        scene.setOnKeyPressed(e->{
            switch(e.getCode()){
                case R -> reset();
                case F1 -> setLevel(1);
                case F2 -> setLevel(2);
                case DIGIT0->move(0);
                case DIGIT1->move(1);
                case DIGIT2->move(2);
                case DIGIT3->move(3);
                case DIGIT4->move(4);
                case DIGIT5->move(5);
            }
        });

        draw();

        s.setScene(scene);
        s.setTitle("DAA Vampire Game PRO");
        s.show();
    }

    public static void main(String[] args){
        launch();
    }
}