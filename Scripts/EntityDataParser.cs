using System;
using System.Collections.Generic;
using UnityEngine;
using Newtonsoft.Json.Linq;

public class EntityDataParser : IEntityDataParser
{
    public EntitySettings ParseEntitySettings(Dictionary<string, object> json)
    {
        return new EntitySettings
        {
            Type = json.GetValueOrDefault("type")?.ToString(),
            Name = json.GetValueOrDefault("name")?.ToString(),
            Position = json.ContainsKey("position") ? ParseVector3(json["position"]) : null,
            Rotation = json.ContainsKey("rotation") ? ParseVector3(json["rotation"]) : null,
            Scale = json.ContainsKey("scale") ? ParseVector3(json["scale"]) : null,
            Color = json.ContainsKey("color") ? ParseColor(json["color"].ToString()) : null
        };
    }

    public Vector3 ParseVector3(object vectorData)
    {
        if (vectorData is JArray jArray && jArray.Count == 3)
        {
            return new Vector3(
                jArray[0].ToObject<float>(),
                jArray[1].ToObject<float>(),
                jArray[2].ToObject<float>()
            );
        }

        if (vectorData is float[] floatArray && floatArray.Length == 3)
            return new Vector3(floatArray[0], floatArray[1], floatArray[2]);

        return Vector3.zero;
    }

    public Color ParseColor(string colorValue)
    {
        if (colorValue.StartsWith("#") && ColorUtility.TryParseHtmlString(colorValue, out Color color))
            return color;

        return colorValue.ToLower() switch
        {
            "red" => Color.red,
            "green" => Color.green,
            "blue" => Color.blue,
            "yellow" => Color.yellow,
            "white" => Color.white,
            "black" => Color.black,
            "cyan" => Color.cyan,
            "magenta" => Color.magenta,
            "gray" or "grey" => Color.gray,
            _ => ParseRgbColor(colorValue) ?? Color.white
        };
    }

    private Color? ParseRgbColor(string colorValue)
    {
        if (!colorValue.Contains(",")) return null;

        var parts = colorValue.Split(',');
        if (parts.Length == 3 &&
            float.TryParse(parts[0], out float r) &&
            float.TryParse(parts[1], out float g) &&
            float.TryParse(parts[2], out float b))
        {
            return new Color(r, g, b);
        }

        return null;
    }
}