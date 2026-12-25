import subprocess

command = input("$ ")[:1]
subprocess.run([command]).check_returncode()
print("FLAG: Alpaca{REDACTED}")
