using System;

public class AdapterException : Exception
{
    public AdapterException(string message) : base(message) { }
    public AdapterException(string message, Exception inner) : base(message, inner) { }
}