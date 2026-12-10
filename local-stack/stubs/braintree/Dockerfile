FROM python:3.13-alpine
RUN apk add --no-cache openssl && mkdir /stub && openssl req -x509 -newkey rsa:2048 -nodes -days 3650 \
    -subj /CN=stub.braintreegateway.com -addext subjectAltName=DNS:stub.braintreegateway.com \
    -keyout /stub/key.pem -out /stub/cert.pem
COPY server.py /stub/server.py
CMD ["python", "-u", "/stub/server.py"]
