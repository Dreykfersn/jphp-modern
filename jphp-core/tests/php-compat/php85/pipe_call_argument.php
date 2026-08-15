<?php

function twice_for_argument($value) {
    return $value * 2;
}

function show_argument($value) {
    echo $value ? "argument-ok\n" : "argument-wrong\n";
}

show_argument(5 + 2 |> 'twice_for_argument' == 14);
