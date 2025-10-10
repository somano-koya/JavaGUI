/**
 * Ｑ学習を行うクラス
 */
import java.security.SecureRandom;
public class QLearning {
  
  /**
   * Ｑ学習を行うオブジェクトを生成する
   * @param states  状態数
   * @param actions 行動数
   * @param alpha   学習率（0.0〜1.0）
   * @param gamma   割引率（0.0〜1.0）
   */
  public QLearning(int states, int actions, double alpha, double gamma)
  {
    this.states = states;
    this.actions = actions;
	  this.qTable = new double[states][actions];
	  this.alpha = alpha;
	  this.gamma = gamma;
    this.td_error = 0.0;
    
    // Qテーブルの初期化
    for (int i = 0; i < states; i++) {
      for (int j = 0; j < actions; j++) {
        qTable[i][j] = 0.0;
      }
    }
  }

  /**
   * epsilon-Greedy 法により行動を選択する
   * @param state   現在の状態
   * @param epsilon ランダムに行動を選択する確率（0.0〜1.0）
   * @return 選択された行動番号
   */
  public int selectAction(int state, double epsilon)
  {
    /*確率 ε（0.0 ≦ ε ≦ 1.0）でランダムに行動を選択する */
    /* 0.0 ~ 1.0の範囲の変数を用意する */
    SecureRandom secureRandom = new SecureRandom();
    double rand = secureRandom.nextDouble();
    /* epsilon より rand が小さい場合, ランダムに行動する*/
    if (rand < epsilon) {
      /* 0 ~ 3 のランダムな行動を返す */
      return secureRandom.nextInt(4);
    }
    /* それ以外では、Q 値が最大の行動を選択する．*/
	  else{
      /* デフォルトのQ値の最大値を行動0にする */
      double maxQ = qTable[state][0];
      int action = 0;
      /* Q値の最大値を更新して, Q 値が最大の行動を選択する. */
      for (int i = 1; i < qTable[state].length; i++) {
        /* 行動iでのQ値がmaxQより大きければ, Q値と行動を更新 */
        if (qTable[state][i] > maxQ) {
          maxQ = qTable[state][i];
          action = i;
        }
        /*もしそのような行動が複数あるならば、それらからランダムに選択する*/
        else if (qTable[state][i] == maxQ) {
          /* 50% の確率で行動を選択する */
          if (secureRandom.nextBoolean()) {
            action = i;
          }
        }
      }
      /* 行動を返す */
      return action;
    }
  }
  
  /**
   * Greedy 法により行動を選択する
   * @param state   現在の状態
   * @return 選択された行動番号
   */
  public int selectAction(int state)
  {
    SecureRandom secureRandom = new SecureRandom();
    /* デフォルトのQ値の最大値を行動0にする */
    double maxQ = qTable[state][0];
    int action = 0;
    /* Q値の最大値を更新して, Q 値が最大の行動を選択する. */
    for (int i = 1; i < qTable[state].length; i++) {
      /* 行動iでのQ値がmaxQより大きければ, Q値と行動を更新 */
      if (qTable[state][i] > maxQ) {
        maxQ = qTable[state][i];
        action = i;
      }
    }
      /* 行動を返す */
    return action;
  }
  
  /**
   * Ｑ値を更新する
   * @param before 状態
   * @param action 行動
   * @param after  遷移後の状態
   * @param reward 報酬
   */
  public void update(int before, int action, int after, double reward)
  {
    double newQ; // 避難用の変数
    /* Q値の時間差分方程式 */
    /* Q(s,a) = Q(s,a) + α[(r(s') + γmaxQ(s',a')) - Q(s,a)] */
    newQ = qTable[before][action] + this.alpha * ((reward + this.gamma * getMaxQ(after)) - qTable[before][action]);

    /* Q値を更新 */
    this.qTable[before][action] = newQ;

    /* 時間差誤差を計算して保存 */
    this.td_error = Math.abs((reward + this.gamma * getMaxQ(after)) - qTable[before][action]);
  }

  //状態 state における Q 値の最大値を取得する
  private double getMaxQ(int state) {
    double maxQ = qTable[state][0];
    for (int i = 1; i < qTable[state].length; i++) {
      if (qTable[state][i] > maxQ) {
        maxQ = qTable[state][i];
      }
    }
    return maxQ;
  }

  //TD誤差を取得する
  public double getTDError() {
    return this.td_error;
  }
  
   //フィールド
	private double[][] qTable = null;
	private double alpha = 0;
	private double gamma = 0;	
  private double td_error = 0;
  private int states = 0; // 状態数
  private int actions = 0; // 行動数
}
