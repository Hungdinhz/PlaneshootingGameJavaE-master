# ✈️ AIR FORCE NEON — Plane Shooting Game

<div align="center">

**Trò chơi bắn máy bay 2D được phát triển bằng Java Swing**

![Java](https://img.shields.io/badge/Java-17+-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/Java_Swing-GUI-007396?style=for-the-badge&logo=java&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-green?style=for-the-badge)
![Status](https://img.shields.io/badge/Status-Playable-brightgreen?style=for-the-badge)

</div>

---

## 📖 Giới thiệu

**Air Force Neon** là trò chơi bắn máy bay (Shoot 'em up) theo chiều dọc, được xây dựng hoàn toàn bằng **Java** với thư viện đồ họa **Swing/AWT**. Người chơi điều khiển máy bay chiến đấu, tiêu diệt từng đợt kẻ địch qua **10 wave** với độ khó tăng dần, sử dụng **3 kỹ năng đặc biệt** và đối đầu với các **Boss** mạnh mẽ.

Game có giao diện phong cách **Neon/Cyberpunk** hiện đại với hiệu ứng phát sáng, HUD trực quan và hệ thống âm thanh sống động.

---

## 🎮 Tính năng chính

| Tính năng | Mô tả |
|---|---|
| 🌊 **10 Wave chiến đấu** | Hệ thống wave với đội hình đa dạng: V-Shape, Sweep, Circle |
| 👹 **3 loại Boss** | Mini-Boss (Wave 3), Elite Mini-Boss (Wave 6), Ultimate Boss (Wave 10) |
| 🎯 **3 kỹ năng đặc biệt** | Spread Shot, Shield, Bomb — mỗi skill có cooldown riêng |
| ⚙️ **3 mức độ khó** | Easy, Medium, Hard — thay đổi HP, tốc độ, sát thương |
| 🔫 **Hệ thống đạn đa dạng** | Đạn thường, đạn xòe (MultiBullet), đạn tự động truy đuổi (HomingBullet) |
| 🎨 **Giao diện Neon** | UI phong cách cyberpunk với hiệu ứng glow, hover, animation |
| 🔊 **Âm thanh** | Nhạc nền loop + hiệu ứng nổ + âm thanh Game Over |
| ⏸️ **Pause/Resume** | Tạm dừng bất cứ lúc nào bằng ESC/P hoặc click nút Pause |
| ♾️ **Chế độ vô hạn** | Sau Wave 10, game tiếp tục với wave ngẫu nhiên tăng dần độ khó |

---

## 🏗️ Kiến trúc dự án

```
PlaneshootingGameJavaE-master/
├── src/
│   ├── main/                    # Package chính — điều khiển game
│   │   ├── App.java             # Entry point (hàm main)
│   │   ├── GameManager.java     # Bộ não game: logic, vẽ, xử lý input
│   │   ├── GamePanel.java       # JPanel + Game Loop (60 FPS)
│   │   ├── WaveManager.java     # Quản lý 10 wave + spawn enemy/boss
│   │   ├── GameState.java       # Enum: MENU, PLAYING, PAUSED, SETTINGS, GAME_OVER
│   │   └── Difficulty.java      # Enum: EASY, MEDIUM, HARD
│   │
│   ├── base/                    # Package nền tảng — abstract classes & interfaces
│   │   ├── EntityGame.java      # Abstract class gốc (x, y, speed, image, bounds)
│   │   ├── Plane.java           # Abstract class cho máy bay (HP, takeDamage)
│   │   ├── Bullet.java          # Abstract class cho đạn (dx, dy, damage)
│   │   ├── Renderable.java      # Interface: draw(Graphics)
│   │   └── Updatable.java       # Interface: update(delta)
│   │
│   ├── entities/                # Package thực thể — các đối tượng trong game
│   │   ├── Player.java          # Máy bay người chơi + 3 skills
│   │   ├── Enemy.java           # Máy bay địch (5 pattern di chuyển)
│   │   ├── Boss.java            # Boss (di chuyển ngang + bắn đạn)
│   │   ├── PlayerBullet.java    # Đạn của người chơi (bay lên)
│   │   ├── EnemyBullet.java     # Đạn của địch (bay xuống)
│   │   ├── HomingBullet.java    # Đạn truy đuổi mục tiêu
│   │   └── MultiBullet.java     # Đạn xòe nhiều hướng
│   │
│   ├── graphics/                # Package đồ họa — hiệu ứng hình ảnh
│   │   ├── Background.java      # Vẽ hình nền
│   │   └── Explosion.java       # Hiệu ứng nổ (animation frames)
│   │
│   ├── sound/                   # Package âm thanh
│   │   └── SoundManager.java    # Quản lý nhạc nền + hiệu ứng âm thanh
│   │
│   └── assets/                  # Tài nguyên
│       ├── images/              # Hình ảnh (background, planes, bullets, boss)
│       └── sounds/              # Âm thanh (nhạc nền, nổ, game over)
│
└── out/                         # Thư mục build output
```

### Sơ đồ class (Class Diagram)

```mermaid
classDiagram
    direction TB

    class Renderable {
        <<interface>>
        +draw(Graphics g)
    }
    class Updatable {
        <<interface>>
        +update(double delta)
    }

    class EntityGame {
        <<abstract>>
        -double x, y
        -int width, height
        -double speed
        -Image image
        +getBounds() Rectangle
    }

    class Plane {
        <<abstract>>
        -int hp
        +takeDamage(int damage)
        +isDead() boolean
    }

    class Bullet {
        <<abstract>>
        -double dx, dy
        -int damage
        +move(double delta)
        +isOutOfScreen() boolean
    }

    class Player {
        -boolean movingLeft/Right/Up/Down
        -double spreadCooldown, shieldCooldown, bombCooldown
        +activateSpreadShot() boolean
        +activateShield() boolean
        +activateBomb() boolean
    }

    class Enemy {
        +Pattern: DOWN, SWEEP_LR, SWEEP_RL, CIRCLE, DEFAULT
        +shoot() Bullet
    }

    class Boss {
        -int maxHp
        +shootHoming() Bullet
        +shootNormal() Bullet
    }

    Renderable <|.. EntityGame
    Updatable <|.. EntityGame
    EntityGame <|-- Plane
    EntityGame <|-- Bullet
    Plane <|-- Player
    Plane <|-- Enemy
    Plane <|-- Boss
    Bullet <|-- PlayerBullet
    Bullet <|-- EnemyBullet
    Bullet <|-- HomingBullet
```

---

## 🎮 Hướng dẫn chơi

### Điều khiển

| Phím | Hành động |
|---|---|
| `←` `→` `↑` `↓` | Di chuyển máy bay |
| `1` hoặc `J` | **Skill 1** — Spread Shot (bắn xòe 5 viên) |
| `2` hoặc `K` | **Skill 2** — Shield (khiên bảo vệ 4 giây) |
| `3` hoặc `L` | **Skill 3** — Bomb (nổ toàn màn hình) |
| `Space` | Bắn đạn xòe đặc biệt (MultiBullet) |
| `ESC` hoặc `P` | Tạm dừng / Tiếp tục |
| `R` | Chơi lại (khi Game Over) |
| **Click chuột** | Tương tác với menu & nút kỹ năng trên HUD |

### Hệ thống kỹ năng

| Skill | Tên | Cooldown | Mô tả |
|---|---|---|---|
| 🟢 **[1]** | Spread Shot | 5 giây | Bắn 5 viên đạn xòe ra nhiều hướng |
| 🔵 **[2]** | Shield | 12 giây | Tạo khiên neon bảo vệ toàn diện trong 4 giây, chặn mọi sát thương |
| 🔴 **[3]** | Bomb | 20 giây | Xóa sạch tất cả đạn địch trên màn hình + gây 15 damage cho mọi kẻ địch/boss |

### Hệ thống điểm

| Hành động | Điểm |
|---|---|
| Tiêu diệt Enemy thường | +10 |
| Enemy đâm vào Player | +20 |
| Tiêu diệt Mini-Boss (Wave 3) | +150 |
| Tiêu diệt Elite Boss (Wave 6) | +300 |
| Tiêu diệt Ultimate Boss (Wave 10) | +1000 |
| Tiêu diệt Boss khác | +200 |

---

## 🌊 Hệ thống Wave

Game có **10 wave chính** với đội hình và kẻ địch đa dạng:

| Wave | Đội hình | Chi tiết |
|---|---|---|
| **1** | V-Shape | 5 enemy bay thẳng xuống theo đội hình chữ V |
| **2** | Sweep | 6 enemy càn quét chéo qua lại |
| **3** | 🔥 **Mini-Boss** | Boss HP 40 (kích thước nhỏ) + 2 đệ tử hộ tống |
| **4** | Circle | 8 enemy di chuyển xoắn ốc |
| **5** | Sweep+ | 8 enemy càn quét nhanh hơn, HP cao hơn |
| **6** | 🔥 **Elite Mini-Boss** | Boss HP 75 (kích thước vừa) + 4 đệ tử V-shape |
| **7** | Circle+ | 10 enemy xoắn ốc, HP và tốc độ cao hơn |
| **8** | Hỗn hợp | 5 V-Shape + 6 Sweep kết hợp |
| **9** | Circle++ | 12 enemy xoắn ốc sát thương cực cao |
| **10** | 💀 **Ultimate Boss** | Boss HP 180 (khổng lồ) + 6 đệ tử càn quét |
| **11+** | Vô hạn | Đội hình ngẫu nhiên, chỉ số tăng dần mỗi wave |

### Chiến thắng & Thất bại

- **🏆 Chiến thắng:** Tiêu diệt Ultimate Boss ở Wave 10
- **💀 Thất bại:** HP người chơi giảm về 0

---

## ⚙️ Hệ thống độ khó

| Thông số | Easy | Medium | Hard |
|---|---|---|---|
| HP người chơi | 8 | 5 | 3 |
| Tốc độ người chơi | 550 | 500 | 450 |
| Sát thương người chơi | 2 | 1 | 1 |
| Tốc độ địch | 25 | 35 | 50 |
| Tần suất bắn địch | 5.5 giây | 4.5 giây | 3.0 giây |
| Đạn truy đuổi (HomingBullet) | ❌ | ❌ | ✅ (35% xác suất) |

---

## 👹 Hệ thống Boss

Mỗi Boss có khả năng chiến đấu riêng:

- **Đạn thường (EnemyBullet):** Bắn thẳng xuống từ chính giữa
- **Đạn truy đuổi (HomingBullet):** Bắn từ hai bên cánh, tự động bám theo người chơi
- **Đạn xòe (MultiBullet):** Bắn 4 viên đạn xòe ra mọi hướng (mỗi 5 giây)
- **Va chạm trực tiếp:** Nếu Boss đâm trúng Player → chết ngay lập tức

| Boss | Wave | HP | Kích thước | Tốc độ |
|---|---|---|---|---|
| Mini-Boss | 3 | 40 | 0.7x | 1.2x |
| Elite Mini-Boss | 6 | 75 | 0.85x | 1.3x |
| Ultimate Boss | 10 | 180 | 1.15x | 1.0x |

---

## 🚀 Cài đặt & Chạy game

### Yêu cầu hệ thống

- **Java JDK** 17 trở lên
- **IDE:** IntelliJ IDEA (khuyến nghị), Eclipse, hoặc NetBeans

### Cách 1: Chạy bằng IDE (IntelliJ IDEA)

1. **Clone repository:**
   ```bash
   git clone https://github.com/<username>/PlaneshootingGameJavaE-master.git
   ```

2. **Mở project** trong IntelliJ IDEA → chọn thư mục `PlaneshootingGameJavaE-master`

3. **Đánh dấu thư mục `src`** là **Sources Root:**
   - Click phải vào thư mục `src` → `Mark Directory as` → `Sources Root`

4. **Đánh dấu thư mục `src`** là **Resources Root** (để load assets):
   - Click phải vào thư mục `src` → `Mark Directory as` → `Resources Root`

5. **Chạy game:**
   - Mở file `src/main/App.java` → Click nút ▶ **Run**

### Cách 2: Chạy bằng dòng lệnh

```bash
# Di chuyển vào thư mục project
cd PlaneshootingGameJavaE-master

# Compile tất cả file Java
javac -d out src/**/*.java

# Chạy game (cần copy assets vào thư mục out)
java -cp "out;src" main.App
```

---

## 🧩 Các Design Pattern sử dụng

| Pattern | Áp dụng | Giải thích |
|---|---|---|
| **Singleton** | `GameManager.instance` | Đảm bảo chỉ có 1 instance GameManager duy nhất |
| **Game Loop** | `GamePanel.run()` | Vòng lặp game 60 FPS với delta time |
| **State Machine** | `GameState` enum | Quản lý trạng thái: Menu → Playing → Paused → Game Over |
| **Strategy** | `Enemy.Pattern` enum | Mỗi pattern di chuyển là một chiến lược riêng |
| **Template Method** | `EntityGame` abstract class | Lớp cha định nghĩa cấu trúc, lớp con override `update()` và `draw()` |
| **Observer** | `KeyListener`, `MouseListener` | GameManager lắng nghe sự kiện bàn phím & chuột |
| **Factory** | `Enemy.shoot()` | Tạo loại đạn phù hợp dựa trên điều kiện (thường/homing) |

---

## 🎨 Công nghệ & Thư viện

| Công nghệ | Mục đích |
|---|---|
| **Java 17+** | Ngôn ngữ lập trình chính |
| **Java Swing (JFrame, JPanel)** | Framework giao diện đồ họa |
| **Java AWT (Graphics2D)** | Vẽ 2D: hình ảnh, shape, text, anti-aliasing |
| **Java Sound API (javax.sound)** | Phát nhạc nền và hiệu ứng âm thanh (WAV) |
| **Multi-threading** | Game loop riêng thread + sound effects trên thread riêng |

---

## 📁 Tài nguyên (Assets)

### Hình ảnh (`src/assets/images/`)
| File | Mô tả |
|---|---|
| `background.jpg` | Hình nền game (bầu trời / vũ trụ) |
| `plane1.png` | Máy bay người chơi |
| `enemy1.png` | Máy bay địch |
| `boss.png` | Boss |
| `bullet1.png` | Đạn người chơi |
| `bullet2.png` | Đạn truy đuổi (homing) |
| `bullet3.png` | Đạn địch |

### Âm thanh (`src/assets/sounds/`)
| File | Mô tả |
|---|---|
| `SoundBackground.wav` | Nhạc nền (loop liên tục) |
| `explosion.wav` | Hiệu ứng nổ khi tiêu diệt địch |
| `gameOver.wav` | Âm thanh khi thua game |

---

## 🖼️ Giao diện game

### Các màn hình

1. **Main Menu** — Tiêu đề "AIR FORCE NEON" phát sáng neon + 3 nút: Start, Settings, Exit
2. **Settings** — Chọn độ khó Easy / Medium / Hard với trạng thái `[Active]`
3. **Gameplay** — Màn hình chơi chính với HUD hiển thị HP, Score, Wave, Boss HP, Skill Bar
4. **Pause Overlay** — Phủ lớp tối + nút Resume, Restart, Quit
5. **Game Over** — Hiển thị VICTORY! hoặc GAME OVER + Final Score + nút Restart/Quit

### HUD (Heads-Up Display)

- **Góc trên trái:** Thanh HP (đổi màu xanh → vàng → đỏ theo máu) + Điểm số
- **Trên giữa:** Hiển thị Wave hiện tại
- **Thanh Boss HP:** Xuất hiện khi có Boss (thanh hồng-đỏ phát sáng)
- **Góc trên phải:** Nút Pause hình tròn neon
- **Dưới giữa:** 3 icon kỹ năng với cooldown xoay tròn

---

## 🤝 Đóng góp

Mọi đóng góp đều được chào đón! Hãy:

1. **Fork** repository
2. Tạo **branch** mới: `git checkout -b feature/ten-tinh-nang`
3. **Commit** thay đổi: `git commit -m "Thêm tính năng XYZ"`
4. **Push** lên branch: `git push origin feature/ten-tinh-nang`
5. Tạo **Pull Request**

---

## 📄 License

Dự án này được phát hành dưới giấy phép **MIT License** — xem file [LICENSE](LICENSE) để biết thêm chi tiết.

---

<div align="center">

**Made with ❤️ in Java**

*Air Force Neon — Premium OOP Plane Shooting Game*

</div>
