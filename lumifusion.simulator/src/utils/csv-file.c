#include <stdio.h>
#include <time.h>
#include <unistd.h>
#include <stdlib.h>
#include <string.h>
#include "utils.h"
#include "../core/core.h"
#include <arpa/inet.h>


#define SERVER_IP "10.0.2.2"
#define SERVER_PORT 3000
#define BUFFER_SIZE 1024


int socket_request_for_drone_position(const char *request, char *response_buffer, size_t response_size) {
    int sock;
    struct sockaddr_in server_addr;
    
    sock = socket(AF_INET, SOCK_STREAM, 0);
    if (sock < 0) {
        //printf("ERROR: could not create socket\n");
        return 1;
    }

    server_addr.sin_family = AF_INET;
    server_addr.sin_port = htons(SERVER_PORT);
    if (inet_aton(SERVER_IP, &server_addr.sin_addr) == 0) {
        //printf("ERROR: invalid server IP address\n");
        close(sock);
        return 1;
    }

    //printf("INFO: Attempting to connect to %s:%d\n", SERVER_IP, SERVER_PORT);

    if (connect(sock, (struct sockaddr *)&server_addr, sizeof(server_addr)) < 0) {
        //printf("ERROR: could not connect to socket server - connection refused\n");
        close(sock);
        return 1;
    }

    //printf("INFO: Successfully connected to server\n");

    // Send request
    if (send(sock, request, strlen(request), 0) < 0) {
        //printf("ERROR: failed to send request\n");
        close(sock);
        return 1;
    }
    if (send(sock, "\n", 1, 0) < 0) {
        //printf("ERROR: failed to send newline\n");
        close(sock);
        return 1;
    }

    //printf("INFO: Sent request: %s\n", request);

    // Receive response - read until newline or buffer full
    int bytes, total = 0;
    while (total < (int)(response_size - 1)) {
        bytes = recv(sock, response_buffer + total, 1, 0);
        if (bytes <= 0) break;
        if (response_buffer[total] == '\n') break;
        total += bytes;
    }
    
    if (bytes < 0) {
        //printf("ERROR: failed to receive response\n");
        close(sock);
        return 1;
    }
    
    response_buffer[total] = '\0';
    
    //printf("INFO: Received response: '%s'\n", response_buffer);

    close(sock);
    return 0;
}


int get_num_drones_from_csv() {
    char response[BUFFER_SIZE];
    if (socket_request_for_drone_position("GET_NUM_DRONES", response, sizeof(response)) != 0) {
        return -1;
    }
    return atoi(response);
}

int get_max_coordinate_from_csv() {
    char response[BUFFER_SIZE];
    if (socket_request_for_drone_position("GET_MAX_COORDINATES", response, sizeof(response)) != 0) {
        return -1;
    }
    return atoi(response);
}

int get_max_timesteps_from_csv() {
    char response[BUFFER_SIZE];
    if (socket_request_for_drone_position("GET_MAX_TIMESTEPS", response, sizeof(response)) != 0) {
        return -1;
    }
    return atoi(response);
}

char* get_drone_id_by_index_from_csv(int index) {
    char response[BUFFER_SIZE];
    char request[BUFFER_SIZE];
    snprintf(request, sizeof(request), "GET_DRONE_ID_BY_INDEX %d", index);
    if (socket_request_for_drone_position(request, response, sizeof(response)) != 0) {
        return NULL;
    }
    // Remove newline se existir
    response[strcspn(response, "\r\n")] = 0;
    return strdup(response);
}

Position get_drone_position_by_index_and_timestep(int drone_index, int timestep) {
    Position pos = { -1, -1, -1, timestep };
    char response[BUFFER_SIZE];
    char request[BUFFER_SIZE];
    snprintf(request, sizeof(request), "GET_POSITION_BY_INDEX_AND_TIMESTEP %d %d", drone_index, timestep);
    if (socket_request_for_drone_position(request, response, sizeof(response)) != 0) {
        return pos;
    }
    // Espera resposta no formato "(x,y,z)"
    int x, y, z;
    if (sscanf(response, " ( %d , %d , %d )", &x, &y, &z) != 3 &&
        sscanf(response, "(%d,%d,%d)", &x, &y, &z) != 3) {
        return pos;
    }
    pos.x = x;
    pos.y = y;
    pos.z = z;
    return pos;
}

