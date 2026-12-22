FROM python:3.15.3-slim-trixie
RUN apt-get update && apt-get install -y socat && rm -rf /var/lib/apt/lists/*
RUN pip install --no-cache-dir requests==2.34.2
COPY server.py /
USER nobody:nogroup
CMD ["socat", "-t120", "-T120", "TCP-LISTEN:1337,reuseaddr,fork,max-children=8,readbytes=1026", "EXEC:python3 -u /server.py"]
