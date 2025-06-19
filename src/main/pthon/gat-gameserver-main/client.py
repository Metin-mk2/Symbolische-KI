import pygame
import json
import socket
from network import Network
pygame.font.init()

def request_move_from_java_server(game):
    host = 'localhost'  # oder die IP-Adresse deines Java-Servers
    port = 5001

    # baue das zu sendende JSON zusammen
    data = {
        "board": game["board"],
        "turn": game["turn"],
        "bothConnected": game["bothConnected"],
        "time": game["time"],
        "end": game["end"]
    }

    try:
        with socket.create_connection((host, port), timeout=50) as sock:
            # sende JSON als eine Zeile
            json_data = json.dumps(data)
            sock.sendall((json_data + '\n').encode('utf-8'))

            # empfange Antwort vom Java-Server
            response_line = sock.makefile().readline()
            response = json.loads(response_line)
            move = response["move"]
            return move
    except Exception as e:
        print("Fehler bei Anfrage an Java-Server:", e)
        return None

def main():
    run = True
    clock = pygame.time.Clock()
    n = Network()
    player = int(n.getP())
    print("You are player", player)

    while run:
        clock.tick(60)
        try:
            game = n.send(json.dumps("get"))
            if game is None:
                raise ValueError("Game data is None")
        except:
            run = False
            print("Couldn't get game")
            break

        game = json.loads(game)

        if game["bothConnected"]:
            if (player == 0 and game["turn"] == "r") or (player == 1 and game["turn"] == "b"):
                print("New Board: " + game["board"])
                print("New Time: " + str(game["time"]))

                # hier holst du den Zug vom Java-Server
                move = request_move_from_java_server(game)
                if move is not None:
                    data = json.dumps(move)
                    n.send(data)
                else:
                    print("Kein Zug erhalten, beende...")
                    run = False

while True:
    main()
