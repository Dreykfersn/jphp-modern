<?php

#[Attribute(Attribute::TARGET_CLASS_CONSTANT)]
class CaseTag
{
    public array $payload;

    public function __construct(array $payload)
    {
        $this->payload = $payload;
    }
}

enum State: string
{
    #[CaseTag(['rank' => 1])]
    case Open = 'open';
    case Closed = 'closed';
}

$enum = new ReflectionEnum(State::class);
echo $enum->isEnum() ? "enum\n" : "class\n";
echo $enum->isBacked() ? "backed\n" : "unit\n";
echo $enum->getBackingType()->getName(), "\n";
echo count($enum->getCases()), ':', $enum->hasCase('Open') ? 'yes' : 'no', "\n";

$case = $enum->getCase('Open');
echo get_class($case), ':', $case->getName(), ':', $case->getBackingValue(), "\n";
echo $case->getValue() === State::Open ? "same\n" : "different\n";
echo $case->getEnum()->getName(), "\n";
echo $case->getAttributes()[0]->newInstance()->payload['rank'], "\n";
