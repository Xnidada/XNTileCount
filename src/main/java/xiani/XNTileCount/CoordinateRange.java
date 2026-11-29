package xiani.XNTileCount;

final class CoordinateRange {
    private final int minX;
    private final int minY;
    private final int minZ;
    private final int maxX;
    private final int maxY;
    private final int maxZ;

    private CoordinateRange(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        this.minX = minX;
        this.minY = minY;
        this.minZ = minZ;
        this.maxX = maxX;
        this.maxY = maxY;
        this.maxZ = maxZ;
    }

    static CoordinateRange parse(String input) {
        String[] points = input.trim().split("~", -1);
        if (points.length != 2) {
            throw new IllegalArgumentException("XYZ范围格式错误，应为：x1,y1,z1~x2,y2,z2");
        }
        int[] first = parsePoint(points[0]);
        int[] second = parsePoint(points[1]);
        return fromPoints(first, second);
    }

    static CoordinateRange fromPoints(int[] first, int[] second) {
        return new CoordinateRange(
                Math.min(first[0], second[0]),
                Math.min(first[1], second[1]),
                Math.min(first[2], second[2]),
                Math.max(first[0], second[0]),
                Math.max(first[1], second[1]),
                Math.max(first[2], second[2]));
    }

    private static int[] parsePoint(String input) {
        String[] values = input.trim().split(",", -1);
        if (values.length != 3) {
            throw new IllegalArgumentException("XYZ范围格式错误，应为：x1,y1,z1~x2,y2,z2");
        }
        try {
            return new int[]{Integer.parseInt(values[0].trim()), Integer.parseInt(values[1].trim()), Integer.parseInt(values[2].trim())};
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("XYZ范围必须全部使用整数坐标");
        }
    }

    boolean contains(int x, int y, int z) {
        return x >= minX && x <= maxX && y >= minY && y <= maxY && z >= minZ && z <= maxZ;
    }

    @Override
    public String toString() {
        return "[" + minX + "," + minY + "," + minZ + "]~[" + maxX + "," + maxY + "," + maxZ + "]";
    }
}
