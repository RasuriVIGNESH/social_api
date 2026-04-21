FROM ubuntu:latest
LABEL authors="rasur"

ENTRYPOINT ["top", "-b"]