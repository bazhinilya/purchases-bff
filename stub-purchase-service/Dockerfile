FROM python:3.12-slim AS builder

WORKDIR /app

RUN pip install --no-cache-dir grpcio grpcio-tools protobuf

COPY . .

RUN python -m grpc_tools.protoc \
    -I. \
    --python_out=. \
    --grpc_python_out=. \
    purchase.proto

FROM python:3.12-slim

WORKDIR /app

COPY --from=builder /usr/local/lib/python3.12/site-packages /usr/local/lib/python3.12/site-packages
COPY --from=builder /app /app

EXPOSE 9090

CMD ["python", "stub_server.py"]
