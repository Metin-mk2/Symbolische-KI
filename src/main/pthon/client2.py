import subprocess
import time

# Erst sicherstellen, dass dein Server schon läuft:
# python server.py

if __name__ == "__main__":

    p2 = subprocess.Popen(["python", "./gat-gameserver-main/client.py"])

    p2.wait()