define narrator_character = Character("Alex")
default visits = 0

image bg room = Solid("#25334a")

label start:
    scene bg room
    $ visits += 1
    narrator_character "This is visit [visits]."
    call introduction

    menu:
        "Continue":
            jump ending
        "Look around":
            narrator_character "The room is quiet."

    jump ending

label ending:
    "The end."
    return
