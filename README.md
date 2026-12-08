# Mario-Project
First Year University Project

# 1.Project Overview
The goal of this project is to create a solution to implement the requirements presented to us. The requirements are listemd bellow.

1. Implement a Tilemap for the level as an array of objects. It should load up at the start of the game and mario should be able to jump on the tiles. The camera should also move as Mario moves through the level so the player can continue the level.

2. Implement a movement system for Mario, allowing him to traverse through the level under the players control. Collision detection should also be used when Mario comes into contact with blocks and platforms.

3.  Implement a boss fight at the end of the level. The boss should have different attacks and animations as well as sound effects.

We have decided who is doing what. Prahalath is doing movement, Rishad is doing the boss and Tesadiq is doing Tile set. We decided this in person.

To make the game as best as possible we have decided to focus on the boss battle. That allows us to fully implement the requirements to the best of out ability.

# Mario and Movement (Prahalath)
For my part of the project, I will be focusing on Mario's design, movement and collision detection. I plan to use Piskel to create Mario's character design using the 32x32 scale that we agreed on as a group. I also want to create different sprites for when Mario is standing still, walking and jumping to make his movement look more natural.

For the movement, I will be using Java in Greenfoot to allow Mario to move left and right, as well as jump. I will also need to implement gravity and collision detection so that Mario can jump onto platforms without falling through them. Another part of my task is to make Mario take damage when he comes into contact with Bowser. However, this will be implemented and tested once my teammate has completed Bowser's design and behaviour.

I started by creating a separate project in Greenfoot to develop and test Mario's movement before integrating it into the main group project. I created a Mario class which inherits from the Actor class. I then implemented basic horizontal movement using the left and right arrow keys. I used a variable to control Mario's movement speed so that it can easily be adjusted during testing. I also decided to keep the movement logic in a separate method to make the code easier to read and maintain as I add more features.

After getting Mario's left and right movement working, I moved on to implementing jumping and gravity. I created separate methods for jumping and gravity to keep the code organised. I used variables for vertical velocity, gravity and jump strength so that I could easily adjust how Mario jumps.

I also introduced a boolean variable called onGround to prevent Mario from jumping again while he is already in the air. For initial testing, I used the bottom of the Greenfoot world as a temporary ground level. This allowed me to test Mario's jumping and gravity before implementing collision detection with the platforms designed by my teammate.

After integrating my Mario movement code with the level designed by my teammate, I needed to replace the temporary ground level with proper collision detection. As the ground, platforms, bricks and pipes all use the same Tile class, I was able to use this class to detect collisions with the environment.

I decided to separate horizontal and vertical collision detection to prevent Mario from walking through objects or falling through platforms. I used a for loop to move Mario one pixel at a time and check for collisions during movement. I also added a method to check whether Mario is standing on a tile, allowing him to jump only when he is on the ground.

After getting Mario's basic movement and jumping working, I moved on to implementing collision detection and character animations. I used the Tile class created by my teammate to prevent Mario from walking through objects and falling through the ground or platforms.

For Mario's character design, I worked with eight different 32x32 pixel-art sprites for standing, walking and jumping in both directions. I imported these images into Greenfoot and created a separate method to change Mario's appearance depending on his movement.

I used an animation counter to alternate between the walking sprites and a boolean variable to keep track of which direction Mario is facing. I also improved the jumping system to prevent Mario from continuously jumping when the spacebar is held down.

I decided to keep the movement, collision detection and animation logic in separate methods to make the code easier to understand, maintain and test.

After discussing the boss fight with my teammate, I implemented hit detection to distinguish between Mario touching Bowser's body and jumping onto his head. This allows Mario to attack Bowser without losing health, whilst contact with Bowser's body causes Mario to take damage.

I also implemented an upward knockback system by applying a negative value to Mario's vertical velocity when he lands on Bowser's head. I used the existing gravity system to make the bounce look more natural.

I added a separate method to check whether Mario is falling to prevent Bowser from taking damage when Mario is travelling upwards. Both classes now communicate with each other to handle damage detection and knockback correctly.

After integrating my code with Bowser's behaviour, I tested the damage detection and knockback mechanics. Mario was able to jump onto Bowser's head without taking damage, whilst touching Bowser's body correctly reduced Mario's health.

The upward knockback worked as intended by applying a negative value to Mario's vertical velocity and allowing the existing gravity system to control his movement afterwards. I also tested the damage cooldown to ensure Mario did not lose all his health immediately when touching Bowser.

All the planned tests were successful, and Mario's existing movement, collision detection and character animations continued to work correctly after the new features were introduced.

# Tile set (Tesaddiq)
Using Piskel I was able to make a few different designs for the ground and platforms. I also made some designs for pipes and bricks, although I might not use all of them. There was a bit of trial and error when it came to making the pipes. I had to make sure it fit in the 32x32 scale that we chose as a group. I struggled with giving the illusion that the top of the pipe was thicker and open. A solution I found was to make the sides of the pipe in the pipe_base.png slimmer so that in the pipe_top.png I could use the new extra space to make the pipe thicker.

I used a string as a map for the buildLevel() method I made. The method reads the map and places the tiles and gorund according to what is on the map. it counts each character in the string as a 32x32 square and places the correct tile depending on what character is in that positon.

I also have a moveCamera() method. It does not actually move the camera. it instead gives us an illusion of it. It waits for Mario to reach the middle of the screen. Once this happens all the tiles on the screen shift continusly until Mario reaches the end of the level. The code also works to keep Mario and bowser where they need to be on the screen by moving them as well.

I also have a started() method. This is already built into the Greenfoots world class and it begins once the game plays. I have used it to start playing the background music. I use the stopped() to pause the music when the game is paused. It lets the game remember where to continue from once resumed. Without the stopped() the music continues playing when paused.

The checkWin() method gives the player a win condition. It checks if bowser is still in play. Once Bowser is defeated it will present the player with a "you win" message and play the victory music. The game also stops which lets players replay the game if they wish.

# Boss (Rishad)
I got started on the Boss by making a still placeholder sprite with a dimension of 64x64. The size is larger to show this enemy is of a higher significance and should be prioritized as the 'Boss' enemy to the player. After that was completed I got started on the code.

This project was coded on Greenfoot Java, so under the Actors class I created a subclass named 'Bowser'. As I worked through adding each feature, I would add a comment listing that feature, slowly completing my checklist of priorities. The first was to give Bowser HP. First I needed to create a integer variable named maxHP to give him 10 hit points, and another integer variable named hp and assigned him 10 hp so he starts at full maxHP. In an act() loop, when the game runs it constantly checks the HP, and if HP is less than or equal to 0, Bowser gets removed.

I created a variable that makes Bowser patrol walking left and right. It is simple, but to be touched on later. I then used the constructor to add the placeholder image for the Boss to represent Bowser as the normalImage, and created a separate hurtImage, which I edited through the code to be set under a red transparent box to fill the image. This will be used later. I then call simplepatrol in the act() loop so it constantly runs.

I created a method called checkHeadStomp(), the code checks if the invincibility timer is higher than zero. I wasn't able to access Mario's current code from my teammate, but I was able to check for the Actor 'Mario'. The code stops if Mario isn't there. The code finds Mario if he is touching Bowser, it then calculates Mario's feet and Bowser's head area. If both Mario's feet and Bowser's head align properly, the stomp reduces Bowser's HP and pushes him upwards 22 pixels. 

I then worked on the takeDamage() module, which simply put, checks the current HP and reduces it by 1, then it starts the invincibility timer so he doesn't get hit again immediately.

To ensure that the Boss wouldn't immediately die after colliding with his hitbox once, it was important to give him an invincibility timer in between hits. I assigned him 30 frames of invincibility. The act() loop then checks as soon as his HP goes down, what the invincibility timer is at. The code then alternates between the red and normal picture every few frames so the player can see Bowser was hit clearly. 

This is what I had done for the version one, I then waited for my teammates to work on a few functions on their side. I was only able to work on Bowser's code, so I waited for my teammates to make sure Mario can get damaged by Bowser's body, but not his head, and that Bowser automatically spawns in the game instead of having to drag and drop him in.

Onto version two, I created a few action sprites on Piskel to show what Bowser is doing. Whether he is walking left/right, standing or resting. As gravity wasn't yet, the first part of the code I edited was the Physics. I created the applyGravity module which makes Bowser slowly fall down and recognises solid tiles as a stop to gravity. Due to a few bugs I had to make sure Bowser was on ground/tile with checkGround() so he only jumps while he is on ground.

After that, I added the sprites into the game, implementing them into his patrol. I then also changed his patrol for more variation in his moves. He now patrols the whole camera locked stage and jumps at intervals, resting for 70 frames after a jump so Mario has a window to attack the boss. The time Bowser spent in the air is checked to see if Bowser jumped successfully or accidentally hit a ceiling, if his jump failed, he gets a retry without resting. This is better balance as Mario cannot hit Bowser's head if he is directly below a platform. During testing his jump wasn't functioning as he was colliding with the floor, to fix this, Bowser was nudged up 4px off the floor to ensure that he does not get stuck in the floor while jumping.

Mario bouncing off the bosses' head stopped functioning with new parts of the code added, so I had to remove the previous logic, and make a new bounceMario module which stops gravity when Mario hits Bowser's head, and set his jump velocity high so he gets launched upwards.

Everything else was kept the same, and in final testing all modules worked as functioned. The Boss was ready to use in game with no problem.
