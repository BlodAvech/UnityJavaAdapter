using UnityEngine;

public class Entity : MonoBehaviour
{
    [Header("Component References")]
    public MeshRenderer entityRenderer;
    public Rigidbody entityRigidbody;

    [Header("Entity Data")]
    public int entityId;
    public string entityType;
    public string entityName;

    private void Awake()
    {
        if (entityRenderer != null)
        {
            entityRenderer.material = new Material(entityRenderer.material);
        }
    }

    public void Initialize(int id, string type, string name = null)
    {
        entityId = id;
        entityType = type;
        entityName = name ?? type + id;
        gameObject.name = entityName;

        if (entityRenderer == null) entityRenderer = GetComponentInChildren<MeshRenderer>();
        if (entityRigidbody == null) entityRigidbody = GetComponent<Rigidbody>();
    }

    public void SetPosition(Vector3 position)
    {
        transform.position = position;
    }

    public void SetRotation(Vector3 rotation)
    {
        transform.rotation = Quaternion.Euler(rotation);
    }

    public void SetScale(Vector3 scale)
    {
        transform.localScale = scale;
    }

    public void SetColor(Color color)
    {
        if (entityRenderer != null)
        {
            entityRenderer.material.color = color;
        }
    }

    public object GetObjectData()
    {
        return new
        {
            id = entityId,
            type = entityType,
            name = entityName,
            position = new float[] { transform.position.x, transform.position.y, transform.position.z },
            rotation = new float[] { transform.eulerAngles.x, transform.eulerAngles.y, transform.eulerAngles.z },
            scale = new float[] { transform.localScale.x, transform.localScale.y, transform.localScale.z }
        };
    }
}