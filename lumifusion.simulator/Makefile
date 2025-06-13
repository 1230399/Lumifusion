CC = gcc
CFLAGS = -Wall -Wextra -I./src/utils -I./src/core
LDFLAGS = -lrt -lpthread
SRC = src/main.c src/utils/log-file.c src/utils/socket.c src/utils/csv-file.c src/core/space-manager.c src/core/parent.c src/core/createInfo.c src/core/ipc.c
OBJ = $(SRC:.c=.o)
TARGET = simulator-service

all: $(TARGET)

$(TARGET): $(OBJ)
	$(CC) -g -o $@ $^ $(LDFLAGS)

%.o: %.c
	$(CC) $(CFLAGS) -c $< -o $@

clean:
	rm -f $(OBJ) $(TARGET)

c:
	rm -f $(OBJ) 

.PHONY: all clean