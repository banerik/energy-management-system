#!/usr/bin/env python3

import os
import sys
import time
import json
import random
import argparse
from datetime import datetime, timedelta

try:
    import pika
except ImportError:
    pika = None


def generate_measurement(dt: datetime) -> float:
    hour = dt.hour
    base_load = 0.12

    if 0 <= hour < 6:
        profile_weight = 0.04
    elif 6 <= hour < 9:
        profile_weight = 0.32
    elif 9 <= hour < 17:
        profile_weight = 0.18
    elif 17 <= hour < 22:
        profile_weight = 0.54
    else:
        profile_weight = 0.15

    jitter = (random.random() - 0.5) * 0.08
    val = base_load + profile_weight + jitter
    if val < 0.05:
        val = 0.05
    if val > 0.95:
        val = 0.95

    return round(val, 3)


def main():
    parser = argparse.ArgumentParser(description="Device Data Simulator for Smart Metering")
    parser.add_argument("--host", default=os.getenv("RABBITMQ_HOST", "localhost"), help="RabbitMQ host")
    parser.add_argument("--port", type=int, default=int(os.getenv("RABBITMQ_PORT", 5672)), help="RabbitMQ port")
    parser.add_argument("--user", default=os.getenv("RABBITMQ_USERNAME"), help="RabbitMQ user (or set RABBITMQ_USERNAME)")
    parser.add_argument("--password", default=os.getenv("RABBITMQ_PASSWORD"), help="RabbitMQ password (or set RABBITMQ_PASSWORD)")
    parser.add_argument("--queue", default=os.getenv("DEVICE_DATA_QUEUE", "device_data_queue"), help="Queue name")
    parser.add_argument("--device-id", default=os.getenv("DEVICE_ID", "d1111111-1111-1111-1111-111111111111"), help="Device UUID")
    parser.add_argument("--delay", type=float, default=float(os.getenv("SIMULATOR_DELAY_SEC", 1.0)), help="Delay in seconds between messages")
    parser.add_argument("--count", type=int, default=int(os.getenv("TOTAL_READINGS", 144)), help="Number of 10-minute intervals (144 = 24h)")
    parser.add_argument("--date", default=None, help="Target date YYYY-MM-DD (defaults to today)")

    args = parser.parse_args()

    if pika is None:
        print("[ERROR] pika is not installed. Install with 'pip install pika' or run the Spring Boot simulator.")
        sys.exit(1)

    if not args.user or not args.password:
        print("[ERROR] RabbitMQ credentials are required via --user/--password or RABBITMQ_USERNAME/RABBITMQ_PASSWORD.")
        sys.exit(1)

    print(f"[*] Connecting to RabbitMQ at {args.host}:{args.port}...")
    credentials = pika.PlainCredentials(args.user, args.password)
    connection = pika.BlockingConnection(pika.ConnectionParameters(host=args.host, port=args.port, credentials=credentials))
    channel = connection.channel()

    channel.queue_declare(queue=args.queue, durable=True)
    print(f"[*] Connected. Target queue: {args.queue}, Device: {args.device_id}")

    if args.date:
        simulated_time = datetime.strptime(args.date, "%Y-%m-%d")
    else:
        today = datetime.now()
        simulated_time = datetime(today.year, today.month, today.day, 0, 0, 0)

    sent = 0
    try:
        while args.count <= 0 or sent < args.count:
            sent += 1
            measurement_val = generate_measurement(simulated_time)
            epoch_millis = int(simulated_time.timestamp() * 1000)

            payload = {
                "timestamp": epoch_millis,
                "device_id": args.device_id,
                "measurement_value": measurement_val
            }

            channel.basic_publish(
                exchange="",
                routing_key=args.queue,
                body=json.dumps(payload),
                properties=pika.BasicProperties(
                    delivery_mode=2,  # make message persistent
                    content_type="application/json"
                )
            )

            print(f"[{sent}/{args.count}] {simulated_time.strftime('%Y-%m-%d %H:%M:%S')} -> Device {args.device_id}: {measurement_val} kWh")

            simulated_time += timedelta(minutes=10)
            if args.delay > 0:
                time.sleep(args.delay)

    except KeyboardInterrupt:
        print("\n[!] Simulation interrupted by user.")
    finally:
        connection.close()
        print(f"[*] Done. Sent {sent} readings.")


if __name__ == "__main__":
    main()
