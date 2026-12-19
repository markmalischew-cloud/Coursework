CXX ?= g++
FLAGS = -std=c++20 -O2 -Wall -Wextra -Wpedantic
SRC = $(wildcard src/*.cpp)
LIB = $(filter-out src/main.cpp,$(SRC))

linux:
	mkdir -p bin && $(CXX) $(FLAGS) -static -s $(SRC) -o bin/DungeonMaster

windows:
	mkdir -p bin && x86_64-w64-mingw32-g++ $(FLAGS) -static -s $(SRC) -o bin/DungeonMaster.exe

sim:
	mkdir -p bin && $(CXX) $(FLAGS) -Isrc tests/sim.cpp $(LIB) -o bin/sim && ./bin/sim 2000

.PHONY: linux windows sim
