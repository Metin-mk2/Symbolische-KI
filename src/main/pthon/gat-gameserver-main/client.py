# Fixes in the Python client (main script)
import pygame
import json
from network import Network
import socket
pygame.font.init()

def main():
    run = True
    clock = pygame.time.Clock()
    n = Network()
    player = int(n.getP())
    print("You are player", player)

    while run:
        clock.tick(60)
        try:
            #try to send get as a json to server over network, rest is error handling
            game = n.send(json.dumps("get"))
            if game is None:
                raise ValueError("Game data is None")
        except:
            run = False
            print("Couldn't get game")
            break

        #response is also a json, json.loads transforms into a python dictionary
        #dictionary consists of board string, a variable turn which is r or b depending whos turn it is,
        #bothConnected which is True if both players are connected, time which is the left time and end which is False as long as the game isn't finished
        game = json.loads(game)


        #allow input just when both players are in
        if game["bothConnected"]:

            #allow to only give input, when it is your turn
            if player == 0 and game["turn"] == "r":
                #printing not necessary, game["board"] is the way to get the board string
                print("New Board: " + game["board"])
                print("New Time: " + str(game["time"]))


                HOST = 'localhost'
                PORT = 5001  # fixed to match JavaServer port

                data_dict = {
                    "board": game["board"],
                    "turn": "r",
                    "bothConnected" : game["bothConnected"],
                    "time": game["time"],
                    "end": game["end"]
                }

                try:
                    with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as s:
                        s.connect((HOST, PORT))
                        s.sendall((json.dumps(data_dict) + "\n").encode())

                        response = s.recv(1024)
                        response_json = json.loads(response.decode())
                        print("Antwort vom Server:", response_json)

                        data = json.dumps(response_json)
                        print("weuhsgfeluw",data)
                        n.send(data)
                except Exception as e:
                    print("Fehler beim Senden/Empfangen zum/vom JavaServer:", e)
                    run = False
                    break

            elif player == 1 and game["turn"] == "b":
                HOST = 'localhost'
                PORT = 5001  # fixed to match JavaServer port

                data_dict = {
                    "board": game["board"],
                    "turn": "b",
                    "bothConnected" : game["bothConnected"],
                    "time": game["time"],
                    "end": game["end"]
                }

                try:
                    with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as s:
                        s.connect((HOST, PORT))
                        s.sendall((json.dumps(data_dict) + "\n").encode())

                        response = s.recv(1024)
                        response_json = json.loads(response.decode())
                        print("Antwort vom Server:", response_json)

                        data = json.dumps(response_json)
                        print("weuhsgfeluw",data)
                        n.send(data)
                except Exception as e:
                    print("Fehler beim Senden/Empfangen zum/vom JavaServer:", e)
                    run = False
                break

while True:
    main()



