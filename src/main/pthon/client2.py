import subprocess
import time



if __name__ == "__main__":
    # Erster Client
    p2 = subprocess.Popen(["python", "./gat-gameserver-main/client.py"])

    p2.wait()