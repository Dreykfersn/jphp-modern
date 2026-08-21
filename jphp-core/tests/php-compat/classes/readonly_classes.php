<?php

readonly class Coordinate
{
    public int $x;

    public function __construct(int $x)
    {
        $this->x = $x;
    }
}

readonly class PromotedCoordinate
{
    public function __construct(public int $x)
    {
    }
}

readonly class BaseCoordinate
{
    public function __construct(public int $x)
    {
    }
}

readonly class ChildCoordinate extends BaseCoordinate
{
}

$coordinate = new Coordinate(8);
$reflection = new ReflectionClass(Coordinate::class);
echo $coordinate->x, "\n";
echo $reflection->isReadOnly() ? "readonly-class\n" : "mutable-class\n";
echo ($reflection->getModifiers() & ReflectionClass::IS_READONLY) !== 0 ? "modifier\n" : "missing\n";

try {
    $coordinate->extra = 1;
} catch (Error $error) {
    echo "dynamic-error\n";
}

$copy = clone $coordinate;
echo $copy->x, ':', $copy === $coordinate ? 'same' : 'copy', "\n";
$promoted = new PromotedCoordinate(15);
echo $promoted->x, ':', (new ReflectionProperty(PromotedCoordinate::class, 'x'))->isReadOnly()
        ? 'readonly' : 'mutable', "\n";
$child = new ChildCoordinate(21);
echo $child->x, ':', (new ReflectionClass(ChildCoordinate::class))->isReadOnly()
        ? 'readonly-child' : 'mutable-child', "\n";
