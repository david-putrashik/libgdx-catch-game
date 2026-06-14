package com.david.game;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.Input;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.FileReader;
import java.util.ArrayList;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends ApplicationAdapter {
    private SpriteBatch batch;
    private Texture image;
    private Rectangle basket;
    private ShapeRenderer shapeRenderer;
    private float speed;
    private int score;
    private int record;
    private int lives = 3;
    private float spawnTimer;
    private float downSpeedTimer;
    private float ss; //spawnSpeed
    private boolean gameOver = false;
    private BitmapFont font;
    ArrayList<Rectangle> balls = new ArrayList<>();
    ArrayList<Rectangle> toRemove = new ArrayList<>();


    @Override
    public void create() {
        batch = new SpriteBatch();
        image = new Texture("libgdx.png");
        basket = new Rectangle(300, 70, 100, 20);
        shapeRenderer = new ShapeRenderer();
        balls.add(new Rectangle ((float)(Math.random() * 500), 350, 40, 40));
        speed = 125;
        score = 0;
        spawnTimer = 0;
        downSpeedTimer = 0;
        ss = 2f;
        font = new BitmapFont();
        record = 0;
        try {
            BufferedReader rc = new BufferedReader(new FileReader("records.txt"));
            String line;
            while((line = rc.readLine()) != null) {
                int val = Integer.parseInt(line);
                if(val > record) record = val;
            }
        rc.close();
        } catch (Exception e) {
            System.out.println("Файл не найден!");
        }

    }

    @Override
    public void render() {
        if(gameOver) {
            ScreenUtils.clear(0f, 0f, 0f, 1f);
            batch.begin();
            font.draw(batch, "Game Over!", 220, 280);
            font.draw(batch, "Score: " + score, 220, 250);
            font.draw(batch, "Press R to restart", 220, 220);
            font.draw(batch, "Record: " + record, 220, 190);
            batch.end();

            if(Gdx.input.isKeyPressed(Input.Keys.R)){
                ss = 2f;
                score = 0;
                speed = 125;
                lives = 3;
                spawnTimer = 0;
                downSpeedTimer = 0;
                gameOver = false;
                for (Rectangle b : balls) {
                    b.y = 350;
                }

            }

        } else {
        float delta = Gdx.graphics.getDeltaTime();
        spawnTimer += delta;
        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);
        batch.begin();
        batch.draw(image, 140, 210);
        batch.end();
        if(Gdx.input.isKeyPressed(Input.Keys.RIGHT) && basket.x < 548) {
            basket.x += 200 * delta;
        }
        if(Gdx.input.isKeyPressed(Input.Keys.LEFT) && basket.x > 5) {
            basket.x -= 200 * delta;
        }
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.6f, 0.4f, 0.2f, 1f);
        shapeRenderer.rect(basket.x, basket.y, basket.width, basket.height);
        shapeRenderer.end();

        for(Rectangle b : balls) {
            if(basket.overlaps(b)) {
                toRemove.add(b);
                score++;
                System.out.println("Score: " + score);
                if(record < score) {
                    record = score;
                }
            } else {
                b.y -= speed * delta;
                shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
                shapeRenderer.setColor(Color.YELLOW);
                shapeRenderer.rect(b.x, b.y, b.width, b.height);
                shapeRenderer.end();
                if(b.y <=0) {
                    toRemove.add(b);
                    lives--;
                    System.out.println("Промах! ");
                    System.out.println("lives: " + lives);
                    if(lives <= 0) {
                        System.out.println("Lost...");
                        gameOver = true;
                        try {
                            FileWriter fw = new FileWriter("records.txt", true);
                            BufferedWriter bw = new BufferedWriter(fw);
                            bw.write(String.valueOf(record));
                            bw.newLine();
                            bw.close();
                        } catch (Exception e) {
                            System.out.println("Ошибка записи!");
                        }
                    }
                }
            }
        }
        if(spawnTimer >= ss) {
            balls.add(new Rectangle ((float)(Math.random() * 500), 350, 40, 40));
            spawnTimer = 0;
        }
        downSpeedTimer += delta;
        if(downSpeedTimer >= 5f) {
            speed += 10;
            downSpeedTimer = 0;
            if(ss <= 1f) {
                ss = 1f;
            } else {
            ss -= 0.2f;
            }
        }
        balls.removeAll(toRemove);
        toRemove.clear();
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(Color.RED);
            for(int i = 0; i < lives; i++) {
            shapeRenderer.circle(25 + i * 30, 460, 10);
            }
            shapeRenderer.end();
        }
    }

    @Override
    public void dispose() {
        batch.dispose();
        image.dispose();
    }
}
