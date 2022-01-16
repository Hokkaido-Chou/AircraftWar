package edu.hitsz.application;

import edu.hitsz.aircraft.*;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.basic.AbstractFlyingObject;
import edu.hitsz.prop.*;
import org.apache.commons.lang3.concurrent.BasicThreadFactory;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.List;
import java.util.concurrent.*;

/**
 * 游戏主面板，游戏启动
 *
 * @author hitsz
 */
public class Game extends JPanel {

    private int backGroundTop = 0;

    /**
     * Scheduled 线程池，用于任务调度
     */
    private final ScheduledExecutorService executorService;

    /**
     * 时间间隔(ms)，控制刷新频率
     */
    private int timeInterval = 40;

    private final HeroAircraft heroAircraft;
    private final List<AbstractAircraft> enemyAircrafts;
    private final List<BaseBullet> heroBullets;
    private final List<BaseBullet> enemyBullets;

    /**
     * 屏幕中出现的敌机最大数量
     */
    private int enemyMaxNumber = 5;

    /**
     * 当前得分
     */
    private int score = 0;
    /**
     * 当前时刻
     */
    private int time = 0;

    /**
     * 周期（ms)
     * 指示子弹的发射、敌机的产生频率
     */
    private int cycleDuration = 600;
    private int cycleTime = 0;

    // === NEW: 道具容器
    private final List<AbstractProp> props = new LinkedList<>();

    // === NEW: 敌机与道具工厂（仅用于掉落道具；敌机保持你原有的 MobEnemy 生成）
    private PropFactory bloodFactory;
    private PropFactory fireFactory;
    private PropFactory bombFactory;

    // === NEW: （可选）精英机出现概率；保持原有 MobEnemy 生成基础上，偶尔补一个精英机
    private double eliteSpawnProb = 0.35;

    // === CHANGE: 到期“时间戳”，0 表示无 Buff
    private long fireBuffExpireAt = 0L;

    // 基础火力（按你的默认值来）
    private static final int HERO_BASE_SHOOT_NUM = 1;
    private static final int HERO_BASE_POWER     = 30;

    // 火力Buff持续时间（毫秒）
    private static final long FIRE_BUFF_DURATION_MS = 10_000L;


    // === NEW: 精英机掉落概率（例如 45%）
    private double eliteDropProb = 0.45;



    /**
     * 游戏结束标志
     */
    private boolean gameOverFlag = false;

    public Game() {
        heroAircraft = new HeroAircraft(
                Main.WINDOW_WIDTH / 2,
                Main.WINDOW_HEIGHT - ImageManager.HERO_IMAGE.getHeight() ,
                0, 0, 100);

        enemyAircrafts = new LinkedList<>();
        heroBullets = new LinkedList<>();
        enemyBullets = new LinkedList<>();

        /**
         * Scheduled 线程池，用于定时任务调度
         * 关于alibaba code guide：可命名的 ThreadFactory 一般需要第三方包
         * apache 第三方库： org.apache.commons.lang3.concurrent.BasicThreadFactory
         */
        this.executorService = new ScheduledThreadPoolExecutor(1,
                new BasicThreadFactory.Builder().namingPattern("game-action-%d").daemon(true).build());

        //启动英雄机鼠标监听
        new HeroController(this, heroAircraft);

        // === NEW: 初始化三种道具工厂（加血幅度20，英雄上限按 100 配）
        bloodFactory = new BloodPropFactory(20, 100);
        fireFactory  = new FirePropFactory();
        bombFactory  = new BombPropFactory();


    }

    /**
     * 游戏启动入口，执行游戏逻辑
     */
    public void action() {

        // 定时任务：绘制、对象产生、碰撞判定、击毁及结束判定
        Runnable task = () -> {
            try {                          // === NEW: 抓出所有异常，打印出来
                time += timeInterval;

                // 周期性执行（控制频率）
                if (timeCountAndNewCycleJudge()) {
                    System.out.println(time);
                    // 新敌机产生
                    if (enemyAircrafts.size() < enemyMaxNumber) {
                        enemyAircrafts.add(new MobEnemy(
                                (int) (Math.random() * (Main.WINDOW_WIDTH - ImageManager.MOB_ENEMY_IMAGE.getWidth())),
                                (int) (Math.random() * Main.WINDOW_HEIGHT * 0.05),
                                0, 10, 30
                        ));
                    }
                    // （如果你加了精英机生成，也放这里）
                    // === NEW: 按概率再生成一架精英机
                    if (enemyAircrafts.size() < enemyMaxNumber && Math.random() < eliteSpawnProb) {
                        enemyAircrafts.add(new EliteEnemy(
                                (int) (Math.random() * (Main.WINDOW_WIDTH - ImageManager.ELITE_ENEMY_IMAGE.getWidth())),
                                -ImageManager.ELITE_ENEMY_IMAGE.getHeight(),
                                0, 6, 60
                        ));
                    }

                    // 飞机射出子弹
                    shootAction();
                }

                // 子弹移动
                bulletsMoveAction();

                // === 如果加了 propsMoveAction(); 这里照常调用
                propsMoveAction();  // === NEW: 道具下落

                // 飞机移动
                aircraftsMoveAction();

                // 撞击检测
                crashCheckAction();

                // 后处理
                postProcessAction();

                // === NEW: 火力道具到期自动恢复
                if (fireBuffExpireAt != 0L && System.currentTimeMillis() >= fireBuffExpireAt) {
                    heroAircraft.setShootNum(HERO_BASE_SHOOT_NUM);
                    heroAircraft.setPower(HERO_BASE_POWER);
                    fireBuffExpireAt = 0L;  // 清空，表示没有Buff
                }



                //每个时刻重绘界面
                repaint();

                // 游戏结束检查英雄机是否存活
                if (heroAircraft.getHp() <= 0) {
                    executorService.shutdown();
                    gameOverFlag = true;
                    System.out.println("Game Over!");
                }
            } catch (Throwable t) {
                t.printStackTrace();       // === NEW: 打印真正的原因
            }
        };



    /**
     * 以固定延迟时间进行执行
     * 本次任务执行完成后，需要延迟设定的延迟时间，才会执行新的任务
     */
        executorService.scheduleWithFixedDelay(task, timeInterval, timeInterval, TimeUnit.MILLISECONDS);

    }

    //***********************
    //      Action 各部分
    //***********************

    private boolean timeCountAndNewCycleJudge() {
        cycleTime += timeInterval;
        if (cycleTime >= cycleDuration) {
            // 跨越到新的周期
            cycleTime %= cycleDuration;
            return true;
        } else {
            return false;
        }
    }

    private void shootAction() {
        // TODO 敌机射击
        // === NEW: 精英敌机射击（小兵不射）
        for (AbstractAircraft enemyAircraft : enemyAircrafts) {
            if (enemyAircraft instanceof EliteEnemy) {
                enemyBullets.addAll(enemyAircraft.shoot());
            }
        }

        // 英雄射击
        heroBullets.addAll(heroAircraft.shoot());
    }


    private void bulletsMoveAction() {
        for (BaseBullet bullet : heroBullets) {
            bullet.forward();
        }
        for (BaseBullet bullet : enemyBullets) {
            bullet.forward();
        }
    }

    private void aircraftsMoveAction() {
        for (AbstractAircraft enemyAircraft : enemyAircrafts) {
            enemyAircraft.forward();
        }
    }

    // === NEW: 道具移动
    private void propsMoveAction() {
        for (AbstractProp p : props) {
            p.forward();
        }
    }



    /**
     * 碰撞检测：
     * 1. 敌机攻击英雄
     * 2. 英雄攻击/撞击敌机
     * 3. 英雄获得补给
     */
    private void crashCheckAction() {
        // TODO 敌机子弹攻击英雄
        // === NEW: 敌机子弹与英雄机的碰撞判定
        for (BaseBullet bullet : enemyBullets) {
            if (bullet.notValid() || heroAircraft.getHp() <= 0) {
                continue;
            }
            if (heroAircraft.crash(bullet)) {
                heroAircraft.decreaseHp(bullet.getPower());
                bullet.vanish();
            }
        }

        // 英雄子弹攻击敌机
        for (BaseBullet bullet : heroBullets) {
            if (bullet.notValid()) {
                continue;
            }
            for (AbstractAircraft enemyAircraft : enemyAircrafts) {
                if (enemyAircraft.notValid()) {
                    // 已被其他子弹击毁的敌机，不再检测
                    // 避免多个子弹重复击毁同一敌机的判定
                    continue;
                }
                if (enemyAircraft.crash(bullet)) {
                    // 敌机撞击到英雄机子弹
                    // 敌机损失一定生命值
                    enemyAircraft.decreaseHp(bullet.getPower());
                    bullet.vanish();
                    if (enemyAircraft.getHp() <= 0) {   // === NEW: 明确让其消失
                        enemyAircraft.vanish();
                    }

                    if (enemyAircraft.notValid()) {
                        // TODO 获得分数，产生道具补给
// === CHANGE: 普通机不掉道具；精英机按概率掉
                        if (enemyAircraft instanceof EliteEnemy) {
                            // 精英机得分
                            score += 20;

                            // 按概率掉一个道具
                            if (Math.random() < eliteDropProb) {
                                PropFactory pf;
                                double r = Math.random();
                                if (r < 0.33) {
                                    pf = bloodFactory;
                                } else if (r < 0.66) {
                                    pf = fireFactory;
                                } else {
                                    pf = bombFactory;
                                }
                                AbstractProp prop = pf.create(enemyAircraft.getLocationX(), enemyAircraft.getLocationY());
                                props.add(prop);
                            }
                        } else {
                            // 普通机：只加分，不掉道具
                            score += 10;
                        }

                    }
                }
                // 英雄机 与 敌机 相撞，均损毁
                if (enemyAircraft.crash(heroAircraft) || heroAircraft.crash(enemyAircraft)) {
                    enemyAircraft.vanish();
                    heroAircraft.decreaseHp(Integer.MAX_VALUE);
                }
            }
        }

        // Todo: 我方获得道具，道具生效
        // === NEW: 英雄机拾取道具；若为炸弹，先注册订阅者再生效清屏
        for (AbstractProp p : props) {
            if (p.notValid()) {
                continue;
            }
            if (p.crash(heroAircraft) || heroAircraft.crash(p)) {

                if (p instanceof BombProp) {
                    BombProp bomb = (BombProp) p;
                    // 敌机作为订阅者
                    for (AbstractAircraft foe : enemyAircrafts) {
                        if (foe instanceof Subscriber) {
                            bomb.addSubscriber((Subscriber) foe);
                        }
                    }
                    // 敌机子弹作为订阅者
                    for (BaseBullet eb : enemyBullets) {
                        if (eb instanceof Subscriber) {
                            bomb.addSubscriber((Subscriber) eb);
                        }
                    }
                }

                p.apply(heroAircraft);  // Fire：增强；Blood：加血；Bomb：清屏

                if (p instanceof FireProp) {
                    // === NEW: 从现在起计时10秒；如果已经有Buff，则刷新到期时间
                    fireBuffExpireAt = System.currentTimeMillis() + FIRE_BUFF_DURATION_MS;
                }

            }
        }
    }


    /**
     * 后处理：
     * 1. 删除无效的子弹
     * 2. 删除无效的敌机
     * <p>
     * 无效的原因可能是撞击或者飞出边界
     */
    private void postProcessAction() {
        enemyBullets.removeIf(AbstractFlyingObject::notValid);
        heroBullets.removeIf(AbstractFlyingObject::notValid);
        enemyAircrafts.removeIf(AbstractFlyingObject::notValid);
        props.removeIf(AbstractFlyingObject::notValid);   // === NEW: 清理失效道具

    }


    //***********************
    //      Paint 各部分
    //***********************

    /**
     * 重写paint方法
     * 通过重复调用paint方法，实现游戏动画
     *
     * @param  g
     */
    @Override
    public void paint(Graphics g) {
        super.paint(g);

        // 绘制背景,图片滚动
        g.drawImage(ImageManager.BACKGROUND_IMAGE, 0, this.backGroundTop - Main.WINDOW_HEIGHT, null);
        g.drawImage(ImageManager.BACKGROUND_IMAGE, 0, this.backGroundTop, null);
        this.backGroundTop += 1;
        if (this.backGroundTop == Main.WINDOW_HEIGHT) {
            this.backGroundTop = 0;
        }

        // 先绘制子弹，后绘制飞机
        // 这样子弹显示在飞机的下层
        paintImageWithPositionRevised(g, enemyBullets);
        paintImageWithPositionRevised(g, heroBullets);

        paintImageWithPositionRevised(g, enemyAircrafts);

        g.drawImage(ImageManager.HERO_IMAGE, heroAircraft.getLocationX() - ImageManager.HERO_IMAGE.getWidth() / 2,
                heroAircraft.getLocationY() - ImageManager.HERO_IMAGE.getHeight() / 2, null);

        paintImageWithPositionRevised(g, props); // === NEW: 绘制道具


        //绘制得分和生命值
        paintScoreAndLife(g);

    }

    private void paintImageWithPositionRevised(Graphics g, List<? extends AbstractFlyingObject> objects) {
        if (objects.size() == 0) {
            return;
        }

        for (AbstractFlyingObject object : objects) {
            BufferedImage image = object.getImage();
            assert image != null : objects.getClass().getName() + " has no image! ";
            g.drawImage(image, object.getLocationX() - image.getWidth() / 2,
                    object.getLocationY() - image.getHeight() / 2, null);
        }
    }

    private void paintScoreAndLife(Graphics g) {
        int x = 10;
        int y = 25;
        g.setColor(new Color(16711680));
        g.setFont(new Font("SansSerif", Font.BOLD, 22));
        g.drawString("SCORE:" + this.score, x, y);
        y = y + 20;
        g.drawString("LIFE:" + this.heroAircraft.getHp(), x, y);
    }


}
