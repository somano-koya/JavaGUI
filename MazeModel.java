import java.io.*;

/**
 * 強化学習によりゴールまでの経路を学習するクラス
 */
public class MazeModel implements Runnable {
	
  /**
   * 強化学習によりゴールまでの経路を学習するオブジェクトを生成する
   * @param mazeFile 迷路データのファイル名
   */
  public MazeModel(String mazeFile)
  {
    // 迷路データを生成
    mazeData = new MazeData(mazeFile);
    // ロボットを生成
    robot = new Robot(mazeData.getSX(), mazeData.getSY());
  }

  /**
   * 実行用関数
   */
  public void run()
  {
    try {
      
      // ここをがんばって作る

      // ゴール座標の取得
      int gx = mazeData.getGX();
      int gy = mazeData.getGY();

      // ロボットの位置座標を更新
      robot.setX(mazeData.getSX());
      robot.setY(mazeData.getSY());
      

        // 現在の状態を描画する
      mazeView.repaint();

      // 待機しておかないと動きが速すぎる為, 描画がおかしくなる
      Thread.sleep(100);

      // QLearning のインスタンスをつくる
      // 状態数は迷路の幅×高さにする
      int states = mazeData.getWidth() * mazeData.getHeight();
      int actions = 4;
      double alpha = 0.5;
      double gamma = 0.5;
      QLearning q1 = new QLearning(states, actions, alpha, gamma);
      // 学習を行う

      int trials = 500; // 強化学習の試行回数
      int staps = 100; // 1試行あたりの最大ステップ数
      for (int t=0; t <= trials; t++){ // 試行回数だけ繰り返し
        // ロボットの位置を初期位置に戻す
        robot.setX(mazeData.getSX());
        robot.setY(mazeData.getSY());
        for (int s=0; s <= staps; s++){ // ステップ数だけ繰り返し
          // ε-Greedy 法により行動を選択
          // ロボットの現在位置を取得
          int x = robot.getX();
          int y = robot.getY();

          // 現在の状態を取得
          int state = 0;
          state = x + mazeData.getWidth() * y;

          if ( x < 0 || x >= mazeData.getWidth() || y < 0 || y >= mazeData.getHeight() ){
            continue; // 状態が範囲外ならやり直し
          }

          double epsilon = 0.4; // ランダムに行動を選択する確率

          // q1 インスタンスから呼び出す
          int action = q1.selectAction(state, epsilon);

          // 行動に従ってロボットを移動
          if(action == 0){ // 上に移動
            y--;
          }
          else if(action == 1){ // 下に移動
            y++;
          }
          else if(action == 2){ // 左に移動
            x--;
          }
          else if(action == 3){ // 右に移動
            x++;
          }

          if ( x < 0 || x >= mazeData.getWidth() || y < 0 || y >= mazeData.getHeight() ){            
            continue; // 状態が範囲外ならやり直し
          }

          // ロボットの位置座標を更新
          robot.setX(x);
          robot.setY(y);

          // 現在の座標を出力する(デバッグ用)
          System.out.println(x + "," + y);

          // 報酬を設定
          int reward = 0;
          if(x == gx && y == gy){ // ゴールに到達
            reward = 100; // ゴールに到達したら報酬100
          }
          else if(mazeData.get(x, y) == mazeData.BLOCK){ // 壁にぶつかった場合
            reward = -100; // 壁にぶつかったら報酬-100
          }
          else{ // 道の場合
            // なるべく冗長な動きを避けるために、1歩進むごとに報酬-1
            reward = -1; // 1歩進むごとに報酬-1
          }

          // 新しい情報を取得
          int after = x + mazeData.getWidth() * y;

          // q1 インスタンスから呼び出す
          q1.update(state, action, after, reward);

          
          // もし時間差誤差が十分小さくなれば終了 
          if (q1.getTDError() < 0.0001){
            continue; // 時間差誤差が十分小さくなれば終了
          }

          if(x == gx && y == gy){ // ゴールに到達
            break; // ゴールに到達したら終了
          }
          
        }
      }

      // 学習結果を表示

      // ロボットの位置を初期位置に戻す
      robot.setX(mazeData.getSX());
      robot.setY(mazeData.getSY());

      Thread.sleep(100);

      // 現在の状態を描画する
      mazeView.repaint();

      // 1000ms 待機
      Thread.sleep(1000);
      
      for (int i = 0; i < staps; i++){

        // ロボットの現在位置を取得
          int x = robot.getX();
          int y = robot.getY();

          // 現在の状態を取得
          int state = 0;
          state = x + mazeData.getWidth() * y;
          
          // q1 インスタンスから呼び出す
          int action = q1.selectAction(state); // ε=0.0 で最適行動を選択

          // 行動に従ってロボットを移動
          if(action == 0){ // 上に移動
            y--;
          }
          else if(action == 1){ // 下に移動
            y++;
          }
          else if(action == 2){ // 左に移動
            x--;
          }
          else if(action == 3){ // 右に移動
            x++;
          } 

          // ロボットの位置座標を更新
          robot.setX(x);
          robot.setY(y);

          // 現在の状態を描画する
          mazeView.repaint();

          if(x == gx && y == gy){ // ゴールに到達
            break; // ゴールに到達したら終了
          }

          // 速すぎるので 100msec 寝る
          Thread.sleep(100);

          
      }
      

    } catch (Exception e) {
      e.printStackTrace();
      System.exit(-1);
    }
  }
  
  /**
   * 描画用のビューを登録
   */
  public void setView(MazeView view)
  {
    mazeView = view;
  }
  
  /**
   * ロボットオブジェクトを取得する
   * @return ロボットオブジェクト
   */
  public Robot getRobot()
  {
    return robot;
  }
  
  /**
   * 迷路データオブジェクトを取得する
   * @return 迷路データオブジェクト
   */
  public MazeData getMazeData()
  {
    return mazeData;
  }
  
  /** 迷路データ */
  private MazeData mazeData = null;
  /** ロボットデータ */
  private Robot robot = null;

  /** 描画用オブジェクト */
  private MazeView mazeView = null;
}
