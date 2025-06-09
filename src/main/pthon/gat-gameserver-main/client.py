import pygame
import json
from network import Network
import subprocess
import threading
import sys

pygame.font.init()

def log_stderr(stderr):
    while True:
        line = stderr.readline()
        if not line: break
        print("Java stderr:", line.strip())

def main():
    run = True
    clock = pygame.time.Clock()
    n = Network()
    player = int(n.getP())
    print("You are player", player)

    # Start Java-Prozess
    java_process = subprocess.Popen(
        ['java', '-cp', '.:./Prototyp2:./json-20231013.jar', 'AIClient'],
        stdin=subprocess.PIPE,
        stdout=subprocess.PIPE,
        stderr=subprocess.PIPE,
        text=True,
        bufsize=1,
        universal_newlines=True
    )

    # Log Java-Fehler in eigenem Thread
    t = threading.Thread(target=log_stderr, args=(java_process.stderr,))
    t.daemon = True
    t.start()

    try:
        while run:
            clock.tick(60)
            try:
                game = n.send(json.dumps("get"))
                if game is None:
                    raise ValueError("Game data is None")
            except Exception as e:
                print("Error:", e)
                run = False
                break

            game = json.loads(game)

            if game["bothConnected"]:
                if (player == 0 and game["turn"] == "r") or (player == 1 and game["turn"] == "b"):
                    print("New Board:", game["board"])
                    print("New Time:", game["time"])

                    # Sende Daten an Java
                    data_to_java = {
                        "board": game["board"],
                        "time": game["time"],
                        "player": player
                    }
                    json_data = json.dumps(data_to_java)
                    java_process.stdin.write(json_data + '\n')
                    java_process.stdin.flush()

                    # Empfange Zug von Java
                    move_str = java_process.stdout.readline().strip()
                    print("Sending move:", move_str)

                    # Sende Zug an Server
                    n.send(json.dumps(move_str))
    finally:
        java_process.terminate()

while True:
    main()