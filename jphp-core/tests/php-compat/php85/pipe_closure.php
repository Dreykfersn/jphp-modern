<?php

function pipe_left() {
    echo "left\n";
    return 7;
}

function pipe_factory() {
    echo "right\n";
    return function ($value) {
        return $value * 3;
    };
}

echo pipe_left() |> pipe_factory(), "\n";
