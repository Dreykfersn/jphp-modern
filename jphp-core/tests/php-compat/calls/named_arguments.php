<?php

function collect_arguments($first, $second = 'default', ...$rest) {
    echo $first, ':', $second;
    foreach ($rest as $key => $value) {
        echo ':', $key, '=', $value;
    }
    echo "\n";
}

function exact_argument($known = 'ok') {
    return $known;
}

function bump_value(&$value, $amount = 1) {
    $value += $amount;
}

function ordered($first, $second) {
    return $first . $second;
}

function side_effect($value) {
    echo 'eval-', $value, "\n";
    return $value;
}

class NamedTarget {
    public $value;

    public function __construct($prefix = 'P', $value = 'V') {
        $this->value = $prefix . $value;
    }

    public function instance($left, $right = 'R') {
        return $left . $right;
    }

    public static function statik($left, $right = 'R') {
        return $left . $right;
    }
}

collect_arguments(second: 'two', first: 'one');
collect_arguments(first: 'one', extra: 'named-variadic');

$dynamic = 'collect_arguments';
$dynamic(second: 'dynamic-two', first: 'dynamic-one');

$closure = function ($left, $right = 'R') {
    return $left . $right;
};
echo $closure(right: '2', left: '1'), "\n";

$object = new NamedTarget(value: 'value', prefix: 'prefix-');
echo $object->value, "\n";
echo $object->instance(right: '2', left: '1'), "\n";
echo NamedTarget::statik(right: '2', left: '1'), "\n";

$number = 4;
bump_value(amount: 3, value: $number);
echo $number, "\n";

echo ordered(second: side_effect('second'), first: side_effect('first')), "\n";

try {
    exact_argument(unknown: 'value');
} catch (Error $error) {
    echo get_class($error), ":unknown\n";
}
