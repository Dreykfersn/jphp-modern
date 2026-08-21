--TEST--
PHP 8.1 readonly properties and PHP 8.2 readonly classes.
--FILE--
<?php

class Box {
    public readonly int $value;

    public function __construct(int $value) {
        $this->value = $value;
    }
}

class Promoted {
    public function __construct(public readonly string $name) {
    }
}

readonly class Point {
    public int $x;

    public function __construct(int $x) {
        $this->x = $x;
    }
}

$box = new Box(7);
echo $box->value, "\n";
try {
    $box->value = 8;
} catch (Error $e) {
    echo "reassign-error\n";
}
try {
    $box->value++;
} catch (Error $e) {
    echo "increment-error\n";
}
try {
    unset($box->value);
} catch (Error $e) {
    echo "unset-error\n";
}

$promoted = new Promoted('Ada');
echo $promoted->name, "\n";
$point = new Point(11);
echo $point->x, "\n";
try {
    $point->extra = 1;
} catch (Error $e) {
    echo "dynamic-error\n";
}

$copy = clone $point;
echo $copy->x, "\n";

$property = new ReflectionProperty(Box::class, 'value');
var_dump($property->isReadOnly());
$class = new ReflectionClass(Point::class);
var_dump($class->isReadOnly());
var_dump(($class->getModifiers() & ReflectionClass::IS_READONLY) !== 0);

?>
--EXPECT--
7
reassign-error
increment-error
unset-error
Ada
11
dynamic-error
11
bool(true)
bool(true)
bool(true)
