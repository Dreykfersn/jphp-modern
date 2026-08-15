<?php

function twice($value) {
    return $value * 2;
}

function add_three($value) {
    return $value + 3;
}

echo 5 |> 'twice' |> 'add_three', "\n";
