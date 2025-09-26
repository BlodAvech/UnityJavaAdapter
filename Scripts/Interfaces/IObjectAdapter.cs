using System.Collections.Generic;

public interface IObjectAdapter
{
    int CreateObject(Dictionary<string, object> json);
    void ModifyObject(Dictionary<string, object> json);
    void DeleteObject(Dictionary<string, object> json);
}