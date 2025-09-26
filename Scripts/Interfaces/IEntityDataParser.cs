using System.Collections.Generic;
using UnityEngine;

public interface IEntityDataParser
{
    Vector3 ParseVector3(object vectorData);
    Color ParseColor(string colorValue);
    EntitySettings ParseEntitySettings(Dictionary<string, object> json);
}