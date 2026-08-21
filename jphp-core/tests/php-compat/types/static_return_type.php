<?php

class Creator
{
    public static function create(): static
    {
        return new static();
    }

    public static function invalid(): static
    {
        return new Creator();
    }

    public static function optional(bool $create): ?static
    {
        return $create ? new static() : null;
    }
}

class SpecializedCreator extends Creator
{
}

class OverriddenCreator extends Creator
{
    public static function create(): static
    {
        return parent::create();
    }
}

class SelfCreator
{
    public static function createSelf(): self
    {
        return new self();
    }
}

class ParentCreator extends SelfCreator
{
    public static function createParent(): parent
    {
        return new parent();
    }
}

echo get_class(Creator::create()), "\n";
echo get_class(SpecializedCreator::create()), "\n";
echo get_class(OverriddenCreator::create()), "\n";
echo SpecializedCreator::optional(false) === null ? "nullable-static\n" : "unexpected\n";
echo get_class(ParentCreator::createSelf()), ':', get_class(ParentCreator::createParent()), "\n";
try {
    SpecializedCreator::invalid();
} catch (TypeError $error) {
    echo "late-static-error\n";
}

$type = (new ReflectionMethod(Creator::class, 'create'))->getReturnType();
echo $type->getName(), ':', $type->isBuiltin() ? 'builtin' : 'class', "\n";
