# 2048-for-cli
My own implementation of 2048 for modern terminals. Wrote this for my university project. Now that I turned it in I'm publishing it for everyone.

CONTROLS: LEFT - A, LeftKey; RIGHT - D, RightKey; UP - W, UpKey; DOWN - S, DownKey; QUIT - Q; RESTART - R; UNDO - U.

IN MENU: LEFT - LESSER FIELD; RIGHT - BIGGER FIELD; UP - BEGIN THE GAME; QUIT - QUIT THE GAME.

IN GAME: UNDO - UNDO; RESTART - RESTART THE GAME; QUIT - GET BACK INTO THE MENU; DIRECTIONS - MOVE INTO THE CORRESPONDING DIRECTION.

For the game to work properly your terminal has to support ANSI-escape-sequences and 24-bit color.

GAME STORES HIGHSCORE DATA IN THE SAME DIRECTORY AS THE EXECUTABLE FILE IN A "highscores" FILE. QUITTING THE GAME OVERWRITES ALL THE CONTENTS OF ANY EXTENSIONLESS FILE NAMED "highscores" IN THE SAME DIRECTORY AS THE EXECUTABLE FILE IS

THE GAME DOES NOT SUPPORT CELL VALUES MORE THAN 999999

the program was built with JDK 27 so you might need JDK 27 or later to run it or just build it yourself with older JDK (you'll have to get JLine library to do that)
