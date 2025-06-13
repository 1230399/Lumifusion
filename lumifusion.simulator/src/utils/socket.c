#include <stdio.h>
#include <string.h>
#include <unistd.h>
#include <arpa/inet.h>
#include "utils.h"

#define SERVER_IP "127.0.0.1"
#define SERVER_PORT 5000
#define BUFFER_SIZE 256

int receive_showid_from_socket(char *ref_buffer, size_t ref_size, char *showid_buffer, size_t showid_size) {
    int sock;
    struct sockaddr_in server_addr;
    char buffer[BUFFER_SIZE];
    int bytes, total = 0;

    sock = socket(AF_INET, SOCK_STREAM, 0);
    if (sock < 0) {
        //writeInLog("ERROR: could not create socket");
        return 1;
    }

    server_addr.sin_family = AF_INET;
    server_addr.sin_port = htons(SERVER_PORT);
    server_addr.sin_addr.s_addr = inet_addr(SERVER_IP);

    if (connect(sock, (struct sockaddr *)&server_addr, sizeof(server_addr)) < 0) {
        //writeInLog("ERROR: could not connect to socket server");
        close(sock);
        return 1;
    }

    // Receber linha (até \n ou buffer cheio)
    while ((bytes = recv(sock, buffer + total, 1, 0)) > 0 && total < BUFFER_SIZE - 1) {
        if (buffer[total] == '\n') break;
        total += bytes;
    }
    buffer[total] = '\0';

    // Extrair referência e ShowID
    char *dash_ptr = strstr(buffer, " - ");
    if (dash_ptr) {
        // Extrair referência
        size_t ref_len = dash_ptr - buffer;
        if (ref_len >= ref_size) ref_len = ref_size - 1;
        strncpy(ref_buffer, buffer, ref_len);
        ref_buffer[ref_len] = '\0';

        // Extrair ShowID
        char *showid_start = dash_ptr + 3;
        strncpy(showid_buffer, showid_start, showid_size - 1);
        showid_buffer[showid_size - 1] = '\0';

        // Limpar espaços/trailing newline do ShowID
        char *newline = strchr(showid_buffer, '\n');
        if (newline) *newline = '\0';
        size_t len = strlen(showid_buffer);
        while (len > 0 && (showid_buffer[len-1] == ' ' || showid_buffer[len-1] == '\r')) {
            showid_buffer[len-1] = '\0';
            len--;
        }
    } else {
        //writeInLog("ERROR: Could not extract ShowID from received line");
        close(sock);
        return 1;
    }

    close(sock);
    //writeInLog("INFO: Reference and ShowID received from socket");
    return 0;
}

#define SEND_PORT 5001

int send_result_to_server(int result, const char *showid) {
    int sock;
    struct sockaddr_in server_addr;
    char message[BUFFER_SIZE];

    sock = socket(AF_INET, SOCK_STREAM, 0);
    if (sock < 0) {
        //writeInLog("ERROR: could not create socket to send result");
        return 1;
    }

    server_addr.sin_family = AF_INET;
    server_addr.sin_port = htons(SEND_PORT);
    server_addr.sin_addr.s_addr = inet_addr(SERVER_IP);

    if (connect(sock, (struct sockaddr *)&server_addr, sizeof(server_addr)) < 0) {
        //writeInLog("ERROR: could not connect to server on port 5001");
        close(sock);
        return 1;
    }

    snprintf(message, sizeof(message), "%d %s\n", result ? 1 : 0, showid);
    send(sock, message, strlen(message), 0);

    close(sock);
    //writeInLog("INFO: Result sent to server");
    return 0;
}
