package com.zichun2000.dsplab.lab

data class AssessmentItem(
    val id: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int
)

object LearningAssessment {
    /**
     * Form A and Form B are parallel 12-item instruments aligned with Labs 01–05.
     * They assess the same concepts with different wording/numbers to reduce recall
     * effects when the post-test is taken after the learning activities.
     *
     * Before pilot testing, the paired items were refined to keep cognitive demand
     * comparable across forms and the correct-option positions were balanced (3 A,
     * 3 B, 3 C, and 3 D in each form) to reduce answer-position bias.
     */
    val preItems = listOf(
        // Lab 01 · Discrete-time signals (2)
        AssessmentItem(
            "pre_signal_frequency",
            "对于离散正弦信号，在采样点数相同的情况下，提高频率参数主要会带来什么变化？",
            listOf(
                "峰值幅度一定增大",
                "显示的采样点中可以看到更多次振荡",
                "均值一定变为正数",
                "序列变成指数序列"
            ),
            1
        ),
        AssessmentItem(
            "pre_signal_amplitude",
            "如果正弦信号的幅度增至原来的两倍，频率和相位保持不变，其峰峰值如何变化？",
            listOf(
                "减半",
                "保持不变",
                "增至原来的两倍",
                "变为零"
            ),
            2
        ),

        // Lab 02 · Sampling and aliasing (3)
        AssessmentItem(
            "pre_sampling_nyquist",
            "某带限信号的最高频率为 3 kHz。下列哪个采样频率高于奈奎斯特采样率？",
            listOf(
                "3 kHz",
                "5 kHz",
                "1.5 kHz",
                "8 kHz"
            ),
            3
        ),
        AssessmentItem(
            "pre_sampling_alias_frequency",
            "以 4 kHz 的采样频率对 3 kHz 的正弦信号采样，采样序列中观测到的混叠频率是多少？",
            listOf(
                "1 kHz",
                "0.5 kHz",
                "3 kHz",
                "4 kHz"
            ),
            0
        ),
        AssessmentItem(
            "pre_sampling_below_nyquist",
            "当采样频率降到信号频率的两倍以下时，最可能出现什么情况？",
            listOf(
                "总能准确恢复原始模拟信号的频率",
                "混叠可能使观测到的频率与原始频率不同",
                "只有信号幅度发生变化",
                "DFT 频点数自动加倍"
            ),
            1
        ),

        // Lab 03 · Discrete convolution (2)
        AssessmentItem(
            "pre_convolution_length",
            "两个有限长序列分别包含 5 个和 2 个采样点。它们的线性卷积包含多少个采样点？",
            listOf(
                "5",
                "7",
                "6",
                "10"
            ),
            2
        ),
        AssessmentItem(
            "pre_convolution_meaning",
            "下列哪一项正确描述了离散卷积的一个输出样本 y[n]？",
            listOf(
                "x 和 h 各自最大值的差",
                "仅对 x 的所有样本取平均",
                "h 的 DFT 幅值",
                "将 x[k] 与 h[n−k] 对应的样本逐项相乘再求和"
            ),
            3
        ),

        // Lab 04 · DFT and spectrum (3)
        AssessmentItem(
            "pre_dft_bin_spacing",
            "以 Fs = 8 kHz 采样，并进行 N = 64 点 DFT。相邻频点之间的间隔是多少？",
            listOf(
                "125 Hz",
                "64 Hz",
                "500 Hz",
                "8000 Hz"
            ),
            0
        ),
        AssessmentItem(
            "pre_dft_resolution",
            "保持 Fs 不变，将采样点数 N 从 64 增加到 128。DFT 的频点间隔如何变化？",
            listOf(
                "增至原来的两倍",
                "减半",
                "保持不变",
                "变为 N"
            ),
            1
        ),
        AssessmentItem(
            "pre_dft_leakage",
            "正弦信号的频率介于两个 DFT 频点之间。对于本实验中的有限长序列，最可能出现哪种频谱？",
            listOf(
                "频谱能量一定全部集中在一个频点上",
                "采样频率变为零",
                "能量分散到多个相邻频点",
                "时域幅度变为零"
            ),
            2
        ),

        // Lab 05 · FIR low-pass filtering (2)
        AssessmentItem(
            "pre_fir_passband",
            "一个 FIR 低通滤波器的截止频率为 0.20Fs。下列哪个正弦分量最可能得到较好的保留？",
            listOf(
                "0.30Fs",
                "0.40Fs",
                "0.48Fs",
                "0.08Fs"
            ),
            3
        ),
        AssessmentItem(
            "pre_fir_length",
            "保持截止频率不变，增加 FIR 滤波器的抽头数通常会有什么影响？",
            listOf(
                "过渡带可以变窄，但计算量会增加",
                "滤波器自动变成高通滤波器",
                "采样频率降低",
                "冲激响应只剩一个样本"
            ),
            0
        )
    )

    val postItems = listOf(
        // Lab 01 · Discrete-time signals (2)
        AssessmentItem(
            "post_signal_frequency",
            "保持幅度、相位和采样点数不变，降低离散正弦信号的频率参数会有什么结果？",
            listOf(
                "峰峰值一定变为零",
                "幅度自动加倍",
                "显示的采样点中可以看到更少次振荡",
                "信号变成单位冲激"
            ),
            2
        ),
        AssessmentItem(
            "post_signal_amplitude",
            "一个正弦信号的幅度为 A。将幅度改为 3A，频率和相位保持不变，其峰峰值如何变化？",
            listOf(
                "变为原来的三倍",
                "保持不变",
                "变为原来的两倍",
                "变为原来的三分之一"
            ),
            0
        ),

        // Lab 02 · Sampling and aliasing (3)
        AssessmentItem(
            "post_sampling_nyquist",
            "某带限信号的最高频率为 4 kHz。下列哪个采样频率高于奈奎斯特采样率？",
            listOf(
                "5 kHz",
                "10 kHz",
                "7 kHz",
                "4 kHz"
            ),
            1
        ),
        AssessmentItem(
            "post_sampling_alias_frequency",
            "以 8 kHz 的采样频率对 6 kHz 的正弦信号采样。混叠后观测到的较低频率是多少？",
            listOf(
                "1 kHz",
                "6 kHz",
                "8 kHz",
                "2 kHz"
            ),
            3
        ),
        AssessmentItem(
            "post_sampling_above_nyquist",
            "对正弦信号采样时，为什么将 Fs 从低于 2f 提高到远高于 2f 有帮助？",
            listOf(
                "能保证信号幅度变大",
                "能使所有 DFT 系数相同",
                "能降低采样序列因混叠而呈现虚假低频的风险",
                "能将卷积变为时域乘法"
            ),
            2
        ),

        // Lab 03 · Discrete convolution (2)
        AssessmentItem(
            "post_convolution_length",
            "两个有限长序列分别包含 4 个和 3 个采样点。它们的线性卷积包含多少个采样点？",
            listOf(
                "6",
                "5",
                "7",
                "12"
            ),
            0
        ),
        AssessmentItem(
            "post_convolution_meaning",
            "计算离散卷积的 y[n] 时，对于选定的位移 n，需要执行哪种运算？",
            listOf(
                "将两个序列的长度相减",
                "将 x[k] 和 h[n−k] 重叠处的样本逐项相乘，再将乘积相加",
                "只保留最大的输入样本",
                "对 DFT 频点的频率取平均"
            ),
            1
        ),

        // Lab 04 · DFT and spectrum (3)
        AssessmentItem(
            "post_dft_bin_spacing",
            "以 Fs = 12 kHz 采样，并进行 N = 120 点 DFT。相邻频点之间的间隔是多少？",
            listOf(
                "50 Hz",
                "120 Hz",
                "1000 Hz",
                "100 Hz"
            ),
            3
        ),
        AssessmentItem(
            "post_dft_resolution",
            "保持 Fs 不变，将采样点数 N 从 80 增加到 160。DFT 的频点间隔如何变化？",
            listOf(
                "增至原来的两倍",
                "保持不变",
                "减半",
                "变为 N"
            ),
            2
        ),
        AssessmentItem(
            "post_dft_leakage",
            "与频率介于两个 DFT 频点之间的正弦信号相比，频率恰好落在一个 DFT 频点上的正弦信号通常有什么特点？",
            listOf(
                "频谱能量更集中在对应频点上",
                "采样频率变低",
                "时域幅度一定为零",
                "卷积长度增加"
            ),
            0
        ),

        // Lab 05 · FIR low-pass filtering (2)
        AssessmentItem(
            "post_fir_passband",
            "一个 FIR 低通滤波器的截止频率为 0.30Fs。下列哪个分量最可能受到较强的衰减？",
            listOf(
                "0.10Fs",
                "0.45Fs",
                "0.20Fs",
                "直流分量"
            ),
            1
        ),
        AssessmentItem(
            "post_fir_length",
            "两个 FIR 低通滤波器的截止频率相同，但其中一个抽头数多得多。下列哪种说法最符合一般情况？",
            listOf(
                "较长的滤波器一定会变成高通滤波器",
                "较长的滤波器总会降低采样频率",
                "较长的滤波器不再有冲激响应",
                "较长的滤波器可以获得更窄的过渡带，但需要更多计算"
            ),
            3
        )
    )

    // Kept for dashboard fallback compatibility; both forms contain the same number of items.
    val prePostItems: List<AssessmentItem> = preItems

    fun score(items: List<AssessmentItem>, answers: Map<String, Int>): Int =
        items.count { answers[it.id] == it.correctIndex }
}
