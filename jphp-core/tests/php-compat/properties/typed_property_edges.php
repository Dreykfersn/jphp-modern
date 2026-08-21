<?php

declare(strict_types=1);

class StaticCounter
{
    public static int $count = 1;
}

echo StaticCounter::$count, "\n";
StaticCounter::$count += 2;
echo StaticCounter::$count, "\n";
try {
    StaticCounter::$count = [];
} catch (TypeError $error) {
    echo "static-type-error\n";
}
$staticAlias =& StaticCounter::$count;
$staticAlias = 7;
echo StaticCounter::$count, "\n";
try {
    $staticAlias = [];
} catch (TypeError $error) {
    echo "static-reference-type-error\n";
}

class ReflectedValue
{
    public int $value;
}

$object = new ReflectedValue();
$property = new ReflectionProperty(ReflectedValue::class, 'value');
echo $property->isInitialized($object) ? "initialized\n" : "uninitialized\n";
$property->setValue($object, 9);
echo $object->value, ':', $property->isInitialized($object) ? 'initialized' : 'uninitialized', "\n";
try {
    $property->setValue($object, []);
} catch (TypeError $error) {
    echo "reflection-type-error\n";
}
unset($object->value);
echo $property->isInitialized($object) ? "initialized\n" : "unset-uninitialized\n";
try {
    $unused = $object->value;
} catch (Error $error) {
    echo "unset-read-error\n";
}

class StaticLateValue
{
    public static int $value;
}

$staticProperty = new ReflectionProperty(StaticLateValue::class, 'value');
echo $staticProperty->isInitialized() ? "initialized\n" : "static-uninitialized\n";
try {
    $unused = StaticLateValue::$value;
} catch (Error $error) {
    echo "static-read-error\n";
}
$staticProperty->setValue(null, 6);
echo StaticLateValue::$value, ':', $staticProperty->isInitialized() ? 'initialized' : 'uninitialized', "\n";

class ReferencedValue
{
    public int $value = 4;
}

$referenced = new ReferencedValue();
$alias =& $referenced->value;
$alias = 5;
echo $referenced->value, "\n";
try {
    $alias = [];
} catch (TypeError $error) {
    echo "reference-type-error\n";
}
echo $referenced->value, "\n";

class NullableReference
{
    public ?int $value;
}

$nullable = new NullableReference();
$nullableAlias =& $nullable->value;
echo $nullable->value === null ? "reference-null\n" : "reference-other\n";
