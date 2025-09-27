#!/bin/sh

docker build -t calculator .

docker-compose up --build
