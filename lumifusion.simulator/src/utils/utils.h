#ifndef UTILS_H
#define UTILS_H

#include <stdio.h>
#include <time.h>
#include "../core/core.h"

#define LOGFILE "collision_log.log"

void writeInLog(char* s);
void flushFile();
int get_num_drones_from_csv(const char *filename);
int get_max_coordinate_from_csv(const char *filename);
int get_max_timesteps_from_csv(const char *filename);
char* get_drone_id_by_index_from_csv(int index);
Position get_drone_position_by_index_and_timestep(int drone_index, int timestep);
int send_result_to_server(int result, const char *showid);
int receive_showid_from_socket(char *ref_buffer, size_t ref_size, char *showid_buffer, size_t showid_size);
int receive_csv_from_socket();

#endif
