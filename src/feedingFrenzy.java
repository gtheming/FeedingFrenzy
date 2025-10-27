import tester.*;
import javalib.worldimages.*;
import javalib.funworld.*;
import java.awt.Color;
import java.util.Random;

// ======================== List of Background Fish ===========================

// Represents a list of background fish
interface ILoBF {
  // Removes a specified fish from the list
  ILoBF remove(BackgroundFish fish);

  // Adds the background fish
  WorldScene placeAllFish(WorldScene ws);
  
  // Returns the fish at a given coordinate
  ILoBF removeEaten(PlayerFish other);
  
  // Grows the player whenever a fish is eaten
  PlayerFish growPlayer(PlayerFish player);
  
  // Checks if all the background fish have been eaten
  boolean isEmpty();
  
  // Checkes if the player got eaten
  boolean anyFishEatsPlayer(PlayerFish player);
  
  // Moves all fish
  ILoBF moveAll();
}

// Represents a list of background fish
class ConsLoBF implements ILoBF {
  BackgroundFish first;
  ILoBF rest;

  ConsLoBF(BackgroundFish first, ILoBF rest) {
    this.first = first;
    this.rest = rest;
  }
  
  /*
   * TEMPLATE
   *  
   *  FIELDS
   *  first                   - BackgroundFish
   *  rest                    - ILoBF
   *  
   *  METHODS
   *  remove(BackgroundFish)  - ILoBF
   *  placeAllFish(WorldScene)- WorldScene
   *  removeEaten(PlayerFish) - ILoBF
   *  growPlayer(PlayerFish(  - PlayerFish
   *  isEmpty()               - boolean
   *  anyFishEatsPLayer(playerFish) - boolean
   *  moveAll()               - ILoBF
   */

  // Removes a specific background fish from the list
  public ILoBF remove(BackgroundFish fish) {
    if (this.first.equals(fish)) {
      return this.rest;
    } 
    else {
      return new ConsLoBF(this.first, this.rest.remove(fish));
    }
  }

  // Adds the background fish
  public WorldScene placeAllFish(WorldScene ws) {
    WorldScene updated = ws.placeImageXY(this.first.makeFish(), 
        this.first.coords.x, this.first.coords.y);
    return this.rest.placeAllFish(updated);
  }
  
  // Returns the ILoBF without any eaten fish
  public ILoBF removeEaten(PlayerFish other) {
    if (other.canEat(this.first) && this.first.collidesWithPlayer(other)) {
      return this.rest;
    }
    return new ConsLoBF(this.first, this.rest.removeEaten(other));
  }
  
  public PlayerFish growPlayer(PlayerFish player) {
    if (player.canEat(this.first) && this.first.collidesWithPlayer(player)) {
      return this.rest.growPlayer(new PlayerFish(player.size + this.first.size, 
          player.coords.x, 
          player.coords.y, 
          player.color, 
          player.direction));
    }
    
    return this.rest.growPlayer(player);
  }
  
  // Checks if all the background fish have been eaten
  public boolean isEmpty() {
    return false;
  }
  
  // Checkes if the player got eaten
  public boolean anyFishEatsPlayer(PlayerFish player) {
    return (this.first.size > player.size && this.first.collidesWithPlayer(player))
        || this.rest.anyFishEatsPlayer(player);
  }
  
  // Moves all fish
  public ILoBF moveAll() {
    BackgroundFish movedFirst;
    switch (this.first.direction) {
      case "up":
        movedFirst = this.first.moveUp();
        break;
      case "down":
        movedFirst = this.first.moveDown();
        break;
      case "left":
        movedFirst = this.first.moveLeft();
        break;
      case "right":
        movedFirst = this.first.moveRight();
        break;
      default:
        movedFirst = this.first;
        break;
    }
    return new ConsLoBF(movedFirst, this.rest.moveAll());
  }
}

// Represents empty list of BackgroundFish
class MtLoBF implements ILoBF {
  /*
   * TEMPLATE
   * 
   * METHODS
   * remove(BackgroundFish)            - ILoBF
   * placeAllFish(WorldScene)         - WorldScene
   * removeEaten(PlayerFish)          - ILoBF
   * growPlayer(PlayerFish)           - PlayerFish
   * isEmpty()                        - boolean
   * anyFishEatsPlayer(PlayerFish)    - boolean
   * moveAll()                        - ILoBF
   */

  
  // Removing from an empty list results in the same empty list
  public ILoBF remove(BackgroundFish fish) {
    return this;
  }

  // Adds the background fish
  public WorldScene placeAllFish(WorldScene ws) {
    return ws;
  }
  
  //Determines if the player fish has a collision
  public boolean playerCollides(PlayerFish other) {
   return false;
  }
  
  // Base case which should never occur
  public BackgroundFish getBFAt(Posn pos) {
    return new BackgroundFish(0, pos.x, pos.y, Color.BLACK);
  }
  
  //Returns the ILoBF without any eaten fish
  public ILoBF removeEaten(PlayerFish other) {
   return this;
  }
 
  //Represents a list of background fish
  public PlayerFish growPlayer(PlayerFish player) {
    return player;
  }
 
  // Checks if all the background fish have been eaten
  public boolean isEmpty() {
    return true;
  }
  
  // Checkes if the player got eaten
  public boolean anyFishEatsPlayer(PlayerFish player) {
    return false;
  }
  
  // Moves all fish
  public ILoBF moveAll() {
    return this;
  }
}

// ============================= Fish Classes =============================

// Marker interface for all fish types
interface IFish {}

// Abstract class containing shared fields and behavior for all fish
abstract class Fish implements IFish {
  int size;
  Posn coords;
  int vel;
  String direction;
  Color color;

  Fish(int size, int xLoc, int yLoc, Color color) {

    this.size = size;
    this.coords = new Posn(xLoc % 500, yLoc % 500);
    this.color = color;
    this.vel = Math.max(5, Math.min(10, (int)(30 / Math.sqrt(size))));
    this.direction = "right";
  }

  Fish(int size, int xLoc, int yLoc, Color color, String direction) {
    if (xLoc <= 0 - size) {
      xLoc = 600;
    }
    if (yLoc <= 0 - size) {
      yLoc = 400;
    }
    this.size = size;
    this.coords = new Posn(xLoc % (600 + this.size), yLoc % (400 + this.size));
    this.color = color;
    this.vel = Math.max(5, Math.min(10, (int)(30 / Math.sqrt(size))));
    this.direction = direction;
  }
  
  Fish(int size, int xLoc, int yLoc, Color color, int velocity) {

    this.size = size;
    this.coords = new Posn(xLoc % 500, yLoc % 500);
    this.color = color;
    this.vel = velocity;
    this.direction = "right";
  }

  Fish(int size, int xLoc, int yLoc, Color color, String direction, int velocity) {
    if (xLoc <= 0 - size) {
      xLoc = 600;
    }
    if (yLoc <= 0 - size) {
      yLoc = 400;
    }
    this.size = size;
    this.coords = new Posn(xLoc % (600 + this.size), yLoc % (400 + this.size));
    this.color = color;
    this.vel = velocity;
    this.direction = direction;
  }
  
  /*
   * TEMPLATE (abstract, so used by subclasses)
   * 
   * FIELDS
   * size                            - int
   * coords                          - Posn
   * vel                             - int
   * direction                       - String
   * color                           - Color
   * 
   * METHODS
   * makeFish()                      - WorldImage
   */

  // Creates a fish sprite
  public WorldImage makeFish() {
    int h = this.size * 2 / 3;
    int l = this.size;
    WorldImage body = new EllipseImage(l, h, OutlineMode.SOLID, this.color);
    WorldImage tail = new TriangleImage(
        new Posn(0, h / 2), new Posn(l / 4, 0), new Posn(l / 4, h),
        OutlineMode.SOLID, this.color);
    WorldImage fish = new OverlayOffsetImage(body, l * 3 / 5, 0, tail);

    if (this.direction.equals("right")) {
      return new RotateImage(fish, 180);
    } else if (this.direction.equals("down")) {
      return new RotateImage(fish, 270);
    } else if (this.direction.equals("up")) {
      return new RotateImage(fish, 90);
    } else {
      return fish;
    }
  }
}

// Represents the player's fish with movement and eating behavior
class PlayerFish extends Fish {

  PlayerFish(int size, int xLoc, int yLoc, Color color) {
    super(size, xLoc, yLoc, color);
  }

  PlayerFish(int size, int xLoc, int yLoc, Color color, String direction) {
    super(size, xLoc, yLoc, color, direction);
  }
  
  /*
   * TEMPLATE
   * 
   * FIELDS inherited from Fish:
   * size                            - int
   * coords                          - Posn
   * vel                             - int
   * direction                       - String
   * color                           - Color
   * 
   * METHODS
   * canEat(BackgroundFish)          - boolean
   * moveUp()                        - PlayerFish
   * moveDown()                      - PlayerFish
   * moveLeft()                      - PlayerFish
   * moveRight()                     - PlayerFish
   */


  // Determines if the player can eat a background fish
  public boolean canEat(BackgroundFish other) {
    return this.size > other.size;
  }

  // Movement methods for player fish
  public PlayerFish moveUp() {
    return new PlayerFish(size, coords.x, coords.y - vel, color, "up");
  }

  public PlayerFish moveDown() {
    return new PlayerFish(size, coords.x, coords.y + vel, color, "down");
  }

  public PlayerFish moveLeft() {
    return new PlayerFish(size, coords.x - vel, coords.y, color, "left");
  }

  public PlayerFish moveRight() {
    return new PlayerFish(size, coords.x + vel, coords.y, color, "right");
  }
}

// Represents a background fish with direction and comparison logic
class BackgroundFish extends Fish {

  BackgroundFish(int size, int xLoc, int yLoc, Color color) {
    super(size, xLoc, yLoc, color, size / 10);
  }

  BackgroundFish(int size, int xLoc, int yLoc, Color color, String direction) {
    super(size, xLoc, yLoc, color, direction, 50 / size);
  }
  
  /*
   * TEMPLATE
   * 
   * FIELDS inherited from Fish:
   * size                            - int
   * coords                          - Posn
   * vel                             - int
   * direction                       - String
   * color                           - Color
   * 
   * METHODS
   * equals(BackgroundFish)          - boolean
   * moveUp()                        - BackgroundFish
   * moveDown()                      - BackgroundFish
   * moveLeft()                      - BackgroundFish
   * moveRight()                     - BackgroundFish
   * collidesWithPlayer(PlayerFish)  - boolean
   */


  // Checks equality based on size and coordinates
  public boolean equals(BackgroundFish other) {
    return this.size == other.size && this.coords.equals(other.coords);
  }

  // Movement methods for background fish
  public BackgroundFish moveUp() {
    return new BackgroundFish(size, coords.x, coords.y - vel, color, "up");
  }

  public BackgroundFish moveDown() {
    return new BackgroundFish(size, coords.x, coords.y + vel, color, "down");
  }

  public BackgroundFish moveLeft() {
    return new BackgroundFish(size, coords.x - vel, coords.y, color, "left");
  }

  public BackgroundFish moveRight() {
    return new BackgroundFish(size, coords.x + vel, coords.y, color, "right");
  }
  
  public boolean collidesWithPlayer(PlayerFish player) {
    int threshold = Math.max(this.size / 2, player.size / 2);
    int distance = (int)Math.sqrt(Math.pow(this.coords.x - player.coords.x, 2) + 
        Math.pow(this.coords.y - player.coords.y, 2));
    
    return distance <= threshold;
  }
}

// ================================ World ================================

// Represents the game world with player and background fish
class FishWorld extends World {
  Random r = new Random();
  PlayerFish player;
  ILoBF bgf;

  FishWorld(PlayerFish player, ILoBF bgf) {
    this.player = player;
    this.bgf = bgf;
  }
  
  /*
   * TEMPLATE
   * 
   * FIELDS
   * r                               - Random
   * player                          - PlayerFish
   * bgf                             - ILoBF
   * 
   * METHODS
   * makeScene()                     - WorldScene
   * onTick()                        - FishWorld
   * generateRandomFish()           - BackgroundFish
   * worldEnds()                     - WorldEnd
   * onKeyEvent(String)              - FishWorld
   */


  // Draws the current game scene
  @Override
  public WorldScene makeScene() {
    int w = 600;
    int h = 400;
    WorldScene ws = new WorldScene(w, h);
    ws = ws.placeImageXY(new RectangleImage(w, h, OutlineMode.SOLID, new Color(0, 150, 225)),
        w / 2, h / 2);
    WorldScene withFish = this.bgf.placeAllFish(ws);
    return withFish.placeImageXY(this.player.makeFish(),
        this.player.coords.x % w, this.player.coords.y % h);
  }

  // Logic to update world each tick and check for game changing events
  @Override
  public FishWorld onTick() {
    PlayerFish grownPlayer = this.bgf.growPlayer(this.player);
    ILoBF movedFish = this.bgf.moveAll();
    ILoBF remainingFish = movedFish.removeEaten(this.player);
    
    if (this.r.nextInt(450) == 0) {
      BackgroundFish newFish = this.generateRandomFish();
      remainingFish = new ConsLoBF(newFish, remainingFish);
    }
    return new FishWorld(grownPlayer, remainingFish);
  }
  
  public BackgroundFish generateRandomFish() {
    int size = this.r.nextInt(20) + 5; // Sizes between 5 and 25
    int x = this.r.nextInt(600);
    int y = this.r.nextInt(400);
    Color color = new Color(this.r.nextInt(225), this.r.nextInt(225), this.r.nextInt(225));
    int dir = this.r.nextInt(4);
    if (dir == 0) {
      return new BackgroundFish(size, x, y, color, "up");
    }
    else if (dir == 1) {
      return new BackgroundFish(size, x, y, color, "down");
    }
    else if (dir == 2) {
      return new BackgroundFish(size, x, y, color, "left");
    }
    else {
      return new BackgroundFish(size, x, y, color, "right");
    }

    
  }
  
  // End Screen
  public WorldEnd worldEnds() {
    if (this.bgf.anyFishEatsPlayer(this.player)) {
      WorldScene end =
          this.makeScene()
          .placeImageXY(
              new TextImage("You were eaten!", 36, Color.RED), 300, 200);
      return new WorldEnd(true, end);
    } else if (this.bgf.isEmpty()) {
      WorldScene end =
          this.makeScene()
          .placeImageXY(new TextImage("You win!", 36, Color.GREEN), 300, 200);
      return new WorldEnd(true, end);
    } else {
      return new WorldEnd(false, this.makeScene());
    }
  }


  // Handles keyboard input to control player fish
  public FishWorld onKeyEvent(String key) {
    if (key.equals("right") || key.equals("d")) {
      return new FishWorld(player.moveRight(), bgf);
    } else if (key.equals("left") || key.equals("a")) {
      return new FishWorld(player.moveLeft(), bgf);
    } else if (key.equals("up") || key.equals("w")) {
      return new FishWorld(player.moveUp(), bgf);
    } else if (key.equals("down") || key.equals("s")) {
      return new FishWorld(player.moveDown(), bgf);
    } else {
      return this;
    }
  }
}

// =============================== Tests ================================

class ExamplesFeedingFrenzy {
  PlayerFish p1 = new PlayerFish(20, 0, 50, Color.BLACK);
  PlayerFish p2 = new PlayerFish(25, 0, 50, Color.GRAY);  
  PlayerFish p3 = new PlayerFish(100, 100, 50, Color.CYAN);
  
  BackgroundFish b1 = new BackgroundFish(10, 22, 50, Color.RED, "left");
  BackgroundFish b2 = new BackgroundFish(30, 40, 380, Color.BLUE, "up");
  BackgroundFish b3 = new BackgroundFish(15, 100, 250, Color.GREEN, "right");
  BackgroundFish b4 = new BackgroundFish(10, 100, 300, Color.ORANGE, "down");

  ILoBF mtBF = new MtLoBF();
  ILoBF l1 = new ConsLoBF(b4, new ConsLoBF(b3, new ConsLoBF(b2, new ConsLoBF(b1, mtBF))));

  // Tests whether the player fish can eat background fish correctly
  public boolean testCanEat(Tester t) {
    return t.checkExpect(p1.canEat(b1), true)
        && t.checkExpect(p1.canEat(b2), false)
        && t.checkExpect(p1.canEat(b3), true);
  }

  // Tests equals()
  public boolean testEquals(Tester t) {
    return t.checkExpect(b1.equals(b1), true)
        && t.checkExpect(b1.equals(b2), false)
        && t.checkExpect(b3.equals(new BackgroundFish(15, 100, 250, Color.GREEN, "right")), true)
        && t.checkExpect(new Posn(10, 20).equals(new Posn(20, 10)), false)
        && t.checkExpect(new Posn(20, 20).equals(new Posn(20, 20)), true);
  }

  // Tests removal of a background fish from a list
  public boolean testRemove(Tester t) {
    return t.checkExpect(l1.remove(b1), new ConsLoBF(b4, new ConsLoBF(b3, new ConsLoBF(b2, mtBF))));
  }

  // Tests player move()
  public boolean testPlayerMovement(Tester t) {
    return t.checkExpect(p1.moveUp().coords, new Posn(0, 45))
        && t.checkExpect(p1.moveDown().coords, new Posn(0, 55))
        && t.checkExpect(p1.moveLeft().coords, new Posn(-5, 50))
        && t.checkExpect(p1.moveRight().coords, new Posn(5, 50));
  }

  // Tests background move()
  public boolean testBackgroundMovement(Tester t) {
    return t.checkExpect(b1.moveUp().coords, new Posn(0, 40))
        && t.checkExpect(b1.moveDown().coords, new Posn(0, 60))
        && t.checkExpect(b1.moveLeft().coords, new Posn(-10, 50))
        && t.checkExpect(b1.moveRight().coords, new Posn(10, 50));
  }
  
  //Tests collidesWithPlayer()
   public boolean testPlayerCollision(Tester t) {
     return t.checkExpect(this.b1.collidesWithPlayer(this.p2), true)
         && t.checkExpect(this.b2.collidesWithPlayer(this.p3), false)
         && t.checkExpect(this.b3.collidesWithPlayer(this.p1), true);
   }

  // Starts the game
  public void testBigBang(Tester t) {
    FishWorld w = new FishWorld(p1, l1);
    w.bigBang(600, 400, 0.01);
  }
}

// MAIN
class Main {
  Random r = new Random();
  int w = 600;
  int h = 400;
  
  FishWorld world = new FishWorld(new PlayerFish(15, w / 2, h / 2, Color.BLACK), new MtLoBF());
  
  ILoBF generateRandomFishList(int n) {
    if (n <= 0) {
      return new MtLoBF();
    } else {
      BackgroundFish newFish = world.generateRandomFish();
      return new ConsLoBF(newFish, generateRandomFishList(n - 1));
    }
  }
  
  // Generate random fish
  ILoBF randomFishList = generateRandomFishList(20);
  
  // Starts the game
  public void testBigBang(Tester t) {
    world = new FishWorld(world.player, randomFishList);
    world.bigBang(600, 400, 0.03);
  }
}
