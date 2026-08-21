<?php

enum Direction
{
    case North;
    case South;
}

class DirectionBox
{
    public Direction $current;
    public ?Direction $fallback;
}

function keepDirection(Direction $direction): Direction
{
    return $direction;
}

function maybeDirection(?Direction $direction): ?Direction
{
    return $direction;
}

function wideDirection(Direction|stdClass $direction): Direction|stdClass
{
    return $direction;
}

echo Direction::North->name, "\n";
echo count(Direction::cases()), ':', Direction::cases()[1]->name, "\n";
echo Direction::North === Direction::cases()[0] ? "same\n" : "different\n";
echo Direction::South instanceof UnitEnum ? "unit\n" : "not-unit\n";
echo enum_exists(Direction::class) ? "exists\n" : "missing\n";
echo keepDirection(Direction::South) === Direction::South ? "typed\n" : "different\n";
echo maybeDirection(null) === null ? "nullable\n" : "different\n";
echo wideDirection(Direction::North) === Direction::North ? "union\n" : "different\n";

$box = new DirectionBox();
$box->current = Direction::North;
$box->fallback = null;
echo $box->current === Direction::North && $box->fallback === null ? "property\n" : "different\n";
echo match (Direction::South) {
    Direction::North => 'north',
    Direction::South => 'south',
}, "\n";

try {
    new Direction();
} catch (Error $error) {
    echo "construction-error\n";
}

try {
    clone Direction::North;
} catch (Error $error) {
    echo "clone-error\n";
}

$encoded = serialize(Direction::South);
echo $encoded, "\n";
echo unserialize($encoded) === Direction::South ? "canonical\n" : "different\n";
