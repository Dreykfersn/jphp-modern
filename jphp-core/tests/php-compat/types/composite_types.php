<?php

declare(strict_types=1);

interface LeftType {}
interface RightType {}
class BothTypes implements LeftType, RightType {}

function scalar_union(int|string $value): int|string {
    return $value;
}

function object_intersection(LeftType&RightType $value): LeftType&RightType {
    return $value;
}

function dnf_type((LeftType&RightType)|stdClass $value): (LeftType&RightType)|stdClass {
    return $value;
}

echo scalar_union(7), '|', scalar_union('seven'), "\n";
echo get_class(object_intersection(new BothTypes())), "\n";
echo get_class(dnf_type(new BothTypes())), '|', get_class(dnf_type(new stdClass())), "\n";

$union = (new ReflectionFunction('scalar_union'))->getReturnType();
$intersection = (new ReflectionFunction('object_intersection'))->getReturnType();
$dnf = (new ReflectionFunction('dnf_type'))->getReturnType();
echo get_class($union), ':', (string) $union, ':', count($union->getTypes()), "\n";
echo $union->getTypes()[0]->getName(), '|', $union->getTypes()[1]->getName(), "\n";
echo get_class($intersection), ':', (string) $intersection, ':', count($intersection->getTypes()), "\n";
echo get_class($dnf), ':', (string) $dnf, ':', get_class($dnf->getTypes()[0]), "\n";

try {
    scalar_union([]);
} catch (TypeError $error) {
    echo get_class($error), "\n";
}

try {
    object_intersection(new stdClass());
} catch (TypeError $error) {
    echo get_class($error), "\n";
}
