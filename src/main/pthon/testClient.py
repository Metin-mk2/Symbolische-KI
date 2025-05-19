import subprocess
import time

# Erst sicherstellen, dass dein Server schon läuft:
# python server.py

if __name__ == "__main__":
    # Erster Client
    p1 = subprocess.Popen(["python", "./gat-gameserver-main/client.py"])
    # Kurze Verzögerung, damit der Server Zeit hat, Player 0 zu registrieren
    time.sleep(0.5)
    # Zweiter Client
    p2 = subprocess.Popen(["python", "./gat-gameserver-main/client.py"])

    # Warten bis beide Clients fertig sind (optional)
    p1.wait()
    p2.wait()