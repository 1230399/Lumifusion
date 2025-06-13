#include <stdio.h>
#include <string.h>
#include <unistd.h>
#include <arpa/inet.h>
#include "utils.h"

#define SERVER_IP "10.0.2.2"
#define SERVER_PORT 5000
#define BUFFER_SIZE 1024

int socket_request(const char *request, char *response_buffer, size_t response_size) {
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

int receive_showid_from_socket(char *ref_buffer, size_t ref_size, char *showid_buffer, size_t showid_size) {
    char response[BUFFER_SIZE];
    
    if (socket_request("GET_ALL_WAITING_FOR_SIMULATION", response, sizeof(response)) != 0) {
        return 1;
    }

    // Check if server has no proposals
    if (strstr(response, "No hay proposals to simulate") != NULL) {
        //printf("INFO: Server has no proposals to simulate\n");
        return 1; // Return error to retry later
    }

    // Parse response format: "ref - showid"
    char *dash_ptr = strstr(response, " - ");
    if (dash_ptr) {
        // Extract reference
        size_t ref_len = dash_ptr - response;
        if (ref_len >= ref_size) ref_len = ref_size - 1;
        strncpy(ref_buffer, response, ref_len);
        ref_buffer[ref_len] = '\0';

        // Extract ShowID
        char *showid_start = dash_ptr + 3;
        strncpy(showid_buffer, showid_start, showid_size - 1);
        showid_buffer[showid_size - 1] = '\0';

        // Clean trailing spaces/newline from ShowID
        size_t len = strlen(showid_buffer);
        while (len > 0 && (showid_buffer[len-1] == ' ' || showid_buffer[len-1] == '\r' || showid_buffer[len-1] == '\n')) {
            showid_buffer[len-1] = '\0';
            len--;
        }
        
        //printf("INFO: Successfully parsed - Reference: '%s', ShowID: '%s'\n", ref_buffer, showid_buffer);
        return 0;
    } else {
        //printf("ERROR: Could not extract ShowID from received line: '%s'\n", response);
        return 1;
    }
}

int send_result_to_server(int result, const char *showid) {
    char request[BUFFER_SIZE];
    char response[BUFFER_SIZE];
    
    snprintf(request, sizeof(request), "SET_RESULT %s %s", showid, result ? "true" : "false");
    
    if (socket_request(request, response, sizeof(response)) != 0) {
        //writeInLog("ERROR: Failed to send result to server");
        return 1;
    }
    
    //writeInLog("INFO: Result sent to server");
    return 0;
}
