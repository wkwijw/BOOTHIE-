from PIL import Image, ImageDraw
import os
import random
import math

random.seed(42)

OUTPUT = "app/src/main/res/drawable"

os.makedirs(OUTPUT, exist_ok=True)

WIDTH = 1024
HEIGHT = 1024

image = Image.new("RGB", (WIDTH, HEIGHT))
pixels = image.load()

top = (255, 225, 237)
bottom = (255, 247, 250)

for y in range(HEIGHT):
    t = y / HEIGHT

    r = int(top[0] * (1-t) + bottom[0] * t)
    g = int(top[1] * (1-t) + bottom[1] * t)
    b = int(top[2] * (1-t) + bottom[2] * t)

    for x in range(WIDTH):
        pixels[x, y] = (r, g, b)

draw = ImageDraw.Draw(image, "RGBA")

for _ in range(90):
    x = random.randint(0, WIDTH)
    y = random.randint(0, HEIGHT)
    radius = random.randint(2, 9)

    draw.ellipse(
        (x-radius, y-radius, x+radius, y+radius),
        fill=(255, 255, 255, random.randint(70, 150))
    )

for _ in range(15):
    x = random.randint(0, WIDTH)
    y = random.randint(0, HEIGHT)

    draw.text(
        (x, y),
        "♡",
        fill=(220, 130, 165, 100)
    )

path = os.path.join(
    OUTPUT,
    "boothie_texture.png"
)

image.save(path, "PNG", optimize=True)

print("boothie texture generated:", path)